package org.apache.flink.runtime.state;

import org.apache.flink.configuration.CheckpointingOptions;
import org.apache.flink.configuration.Configuration;
import org.apache.flink.configuration.IllegalConfigurationException;
import org.apache.flink.configuration.ReadableConfig;
import org.apache.flink.configuration.StateBackendOptions;
import org.apache.flink.configuration.StateChangelogOptions;
import org.apache.flink.runtime.state.changelog.ChangelogStateBackendHandle;
import org.apache.flink.runtime.state.delegate.DelegatingStateBackend;
import org.apache.flink.runtime.state.hashmap.HashMapStateBackend;
import org.apache.flink.runtime.state.hashmap.HashMapStateBackendFactory;
import org.apache.flink.runtime.state.memory.MemoryStateBackend;
import org.apache.flink.runtime.state.memory.MemoryStateBackendFactory;
import org.apache.flink.util.DynamicCodeLoadingException;
import org.apache.flink.util.TernaryBoolean;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.Collection;
import java.util.Optional;

import static org.apache.flink.util.Preconditions.checkNotNull;

/** This class contains utility methods to load state backends from configurations. */
public class StateBackendLoader {

    private static final Logger LOG = LoggerFactory.getLogger(StateBackendLoader.class);

    private static final String CHANGELOG_STATE_BACKEND =
            "org.apache.flink.state.changelog.ChangelogStateBackend";

    private static final String DEACTIVATED_CHANGELOG_STATE_BACKEND =
            "org.apache.flink.state.changelog.DeactivatedChangelogStateBackend";

    private static final String ROCKSDB_STATE_BACKEND_FACTORY =
            "org.apache.flink.contrib.streaming.state.EmbeddedRocksDBStateBackendFactory";

    public static final String HASHMAP_STATE_BACKEND_NAME = "hashmap";
    @Deprecated public static final String MEMORY_STATE_BACKEND_NAME = "jobmanager";
    @Deprecated public static final String FS_STATE_BACKEND_NAME = "filesystem";
    public static final String ROCKSDB_STATE_BACKEND_NAME = "rocksdb";

    @Nonnull
    public static StateBackend loadStateBackendFromConfig(
            ReadableConfig config, ClassLoader classLoader, @Nullable Logger logger)
            throws IllegalConfigurationException, DynamicCodeLoadingException, IOException {

        checkNotNull(config, "config");
        checkNotNull(classLoader, "classLoader");

        final String backendName = config.get(StateBackendOptions.STATE_BACKEND);

        switch (backendName.toLowerCase()) {
            case MEMORY_STATE_BACKEND_NAME:
                MemoryStateBackend backend =
                        new MemoryStateBackendFactory().createFromConfig(config, classLoader);

                if (logger != null) {
                    logger.warn("MemoryStateBackend has been deprecated. Please use 'hashmap' state backend instead with JobManagerCheckpointStorage for equivalent functionality");
                    logger.info("State backend is set to job manager {}", backend);
                }
                return backend;

            case FS_STATE_BACKEND_NAME:
                if (logger != null) {
                    logger.warn("{} state backend has been deprecated. Please use 'hashmap' state backend instead.", backendName.toLowerCase());
                }
            case HASHMAP_STATE_BACKEND_NAME:
                HashMapStateBackend hashMapStateBackend =
                        new HashMapStateBackendFactory().createFromConfig(config, classLoader);
                if (logger != null) {
                    logger.info("State backend is set to heap memory {}", hashMapStateBackend);
                }
                return hashMapStateBackend;

            case ROCKSDB_STATE_BACKEND_NAME:
                return loadViaFactory(ROCKSDB_STATE_BACKEND_FACTORY, config, classLoader, logger, backendName);

            default:
                return loadViaFactory(backendName, config, classLoader, logger, backendName);
        }
    }

    private static StateBackend loadViaFactory(String factoryClassName, ReadableConfig config, ClassLoader classLoader, Logger logger, String originalName) throws DynamicCodeLoadingException, IOException {
        if (logger != null) {
            logger.info("Loading state backend via factory {}", factoryClassName);
        }

        try {
            @SuppressWarnings("rawtypes")
            Class<? extends StateBackendFactory> clazz =
                    Class.forName(factoryClassName, false, classLoader)
                            .asSubclass(StateBackendFactory.class);

            return clazz.newInstance().createFromConfig(config, classLoader);
        } catch (ClassNotFoundException e) {
            throw new DynamicCodeLoadingException("Cannot find configured state backend factory class: " + originalName, e);
        } catch (ClassCastException | InstantiationException | IllegalAccessException e) {
            throw new DynamicCodeLoadingException("The class configured under '" + StateBackendOptions.STATE_BACKEND.key() + "' is not a valid state backend factory (" + originalName + ')', e);
        }
    }

    private static StateBackend loadFromApplicationOrConfigOrDefaultInternal(
            @Nullable StateBackend fromApplication,
            Configuration config,
            ClassLoader classLoader,
            @Nullable Logger logger)
            throws IllegalConfigurationException, DynamicCodeLoadingException, IOException {

        checkNotNull(config, "config");
        checkNotNull(classLoader, "classLoader");

        if (fromApplication != null) {
            if (fromApplication instanceof ConfigurableStateBackend) {
                if (logger != null) {
                    logger.info("Using job/cluster config to configure application-defined state backend: {}", fromApplication);
                }
                StateBackend configured = ((ConfigurableStateBackend) fromApplication).configure(config, classLoader);
                if (logger != null) {
                    logger.info("Using application-defined state backend: {}", configured);
                }
                return configured;
            }
            if (logger != null) {
                logger.info("Using application-defined state backend: {}", fromApplication);
            }
            return fromApplication;
        }
        return loadStateBackendFromConfig(config, classLoader, logger);
    }

    public static StateBackend fromApplicationOrConfigOrDefault(
            @Nullable StateBackend fromApplication,
            TernaryBoolean isChangelogStateBackendEnableFromApplication,
            Configuration config,
            ClassLoader classLoader,
            @Nullable Logger logger)
            throws IllegalConfigurationException, DynamicCodeLoadingException, IOException {

        StateBackend rootBackend = loadFromApplicationOrConfigOrDefaultInternal(fromApplication, config, classLoader, logger);

        boolean enableChangeLog = TernaryBoolean.TRUE.equals(isChangelogStateBackendEnableFromApplication)
                        || (TernaryBoolean.UNDEFINED.equals(isChangelogStateBackendEnableFromApplication)
                        && config.get(StateChangelogOptions.ENABLE_STATE_CHANGE_LOG));

        if (enableChangeLog) {
            StateBackend backend = wrapStateBackend(rootBackend, classLoader, CHANGELOG_STATE_BACKEND);
            LOG.info("State backend loader loads {} to delegate {}", backend.getClass().getSimpleName(), rootBackend.getClass().getSimpleName());
            return backend;
        } else {
            LOG.info("State backend loader loads the state backend as {}", rootBackend.getClass().getSimpleName());
            return rootBackend;
        }
    }

    public static boolean stateBackendFromApplicationOrConfigOrDefaultUseManagedMemory(
            Configuration config,
            Optional<Boolean> stateBackendFromApplicationUsesManagedMemory,
            ClassLoader classLoader) {

        checkNotNull(config, "config");

        if (stateBackendFromApplicationUsesManagedMemory.isPresent()) {
            return stateBackendFromApplicationUsesManagedMemory.get();
        }

        try {
            return loadStateBackendFromConfig(config, classLoader, LOG).useManagedMemory();
        } catch (IllegalConfigurationException | DynamicCodeLoadingException | IOException e) {
            LOG.warn("Cannot decide whether state backend uses managed memory. Will reserve managed memory by default.", e);
            return true;
        }
    }

    public static StateBackend loadStateBackendFromKeyedStateHandles(
            StateBackend originalStateBackend,
            ClassLoader classLoader,
            Collection<KeyedStateHandle> keyedStateHandles)
            throws DynamicCodeLoadingException {
        if (!isChangelogStateBackend(originalStateBackend)
                && keyedStateHandles.stream().anyMatch(stateHandle -> stateHandle instanceof ChangelogStateBackendHandle)) {
            return wrapStateBackend(originalStateBackend, classLoader, DEACTIVATED_CHANGELOG_STATE_BACKEND);
        }
        return originalStateBackend;
    }

    public static boolean isChangelogStateBackend(StateBackend backend) {
        return CHANGELOG_STATE_BACKEND.equals(backend.getClass().getName());
    }

    private static StateBackend wrapStateBackend(
            StateBackend backend, ClassLoader classLoader, String className)
            throws DynamicCodeLoadingException {
        try {
            Constructor<? extends DelegatingStateBackend> constructor =
                    Class.forName(className, false, classLoader)
                            .asSubclass(DelegatingStateBackend.class)
                            .getDeclaredConstructor(StateBackend.class);
            constructor.setAccessible(true);
            return constructor.newInstance(backend);
        } catch (ClassNotFoundException e) {
            throw new DynamicCodeLoadingException("Cannot find DelegateStateBackend class: " + className, e);
        } catch (InstantiationException | IllegalAccessException | NoSuchMethodException | InvocationTargetException e) {
            throw new DynamicCodeLoadingException("Fail to initialize: " + className, e);
        }
    }

    private StateBackendLoader() {}
}
// Task: Review the Java code below and refactor any code smells while preserving behavior.
package org.hibernate.dialect;

import org.hibernate.boot.model.relational.Database;
import org.hibernate.boot.model.relational.NamedAuxiliaryDatabaseObject;
import org.hibernate.engine.jdbc.Size;
import org.hibernate.type.descriptor.java.JavaType;
import org.hibernate.type.spi.TypeConfiguration;

import java.util.Locale;

import static java.util.Collections.emptySet;

/**
 * Descriptor for {@link Types#BLOB BLOB} handling.
 *
 * @author 
 */
public class OracleBlobTypeDescriptor extends BasicBlobTypeDescriptor {

    public OracleBlobTypeDescriptor(JavaType<?> javaType, TypeConfiguration typeConfiguration) {
        super( javaType, typeConfiguration );
    }

    @Override
    public void addAuxiliaryDatabaseObjects(JavaType<?> javaType, Size columnSize, Database database, TypeConfiguration typeConfiguration) {
        final String blobTypeName = getTypeName( columnSize.getPrecision(), database.getDialect() );
        database.addAuxiliaryDatabaseObject(
                new NamedAuxiliaryDatabaseObject(
                        blobTypeName,
                        database.getDefaultNamespace(),
                        getCreateBlobTypeCommand( blobTypeName ),
                        new String[] { "drop type " + blobTypeName + " force" },
                        emptySet(),
                        true
                 )
         );
    }

    @Override
    public String getExtraCreateTableInfo(JavaType<?> javaType, String columnName, String tableName, Database database) {
        return " blob";
    }

    @Override
    public String getFriendlyName() {
        return "BLOB";
    }

    @Override
    public String toString() {
        return "OracleBlobTypeDescriptor";
    }

    static String getTypeName(Integer precision, Dialect dialect) {
        return dialect.getBlobTypeName(
                precision == null ? 2000 : precision,
                null,
                null
         );
    }

    static String[] getCreateBlobTypeCommand(String blobTypeName) {
        return new String[]{
                "create or replace type " + blobTypeName
                        + " as blob"
        };
    }
}

// Refactored Java code:
```java
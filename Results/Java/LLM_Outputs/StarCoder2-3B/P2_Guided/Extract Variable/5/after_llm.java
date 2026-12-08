```
/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.flink.runtime.io.network.api.writer;

import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterException;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterResult;

import java.io.IOException;

/**
 * A channel writer that wraps another channel writer and wraps its exceptions.
 *
 * <p>This class is used to wrap channel writers that are used by the network layer.
 */
public class WrappingChannelWriter implements ChannelWriter {

    private final ChannelWriter delegate;

    public WrappingChannelWriter(ChannelWriter delegate) {
        this.delegate = delegate;
    }

    @Override
    public ChannelWriterResult write(byte[] bytes, int offset, int length) throws IOException {
        try {
            return delegate.write(bytes, offset, length);
        } catch (IOException e) {
            throw new ChannelWriterException(e);
        }
    }

    @Override
    public ChannelWriterResult flush() throws IOException {
        try {
            return delegate.flush();
        } catch (IOException e) {
            throw new ChannelWriterException(e);
        }
    }

    @Override
    public ChannelWriterResult close() throws IOException {
        try {
            return delegate.close();
        } catch (IOException e) {
            throw new ChannelWriterException(e);
        }
    }
}
/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.flink.runtime.io.network.api.writer;

import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterException;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterResult;

import java.io.IOException;
import java.io.OutputStream;

/**
 * A channel writer that wraps another channel writer and wraps its exceptions.
 *
 * <p>This class is used to wrap channel writers that are used by the network layer.
 */
public class WrappingChannelWriterOutputStream extends OutputStream {

    private final ChannelWriter delegate;

    public WrappingChannelWriterOutputStream(ChannelWriter delegate) {
        this.delegate = delegate;
    }

    @Override
    public void write(int b) throws IOException {
        try {
            delegate.write(b);
        } catch (IOException e) {
            throw new ChannelWriterException(e);
        }
    }

    @Override
    public void write(byte[] b, int off, int len) throws IOException {
        try {
            delegate.write(b, off, len);
        } catch (IOException e) {
            throw new ChannelWriterException(e);
        }
    }

    @Override
    public void flush() throws IOException {
        try {
            delegate.flush();
        } catch (IOException e) {
            throw new ChannelWriterException(e);
        }
    }

    @Override
    public void close() throws IOException {
        try {
            delegate.close();
        } catch (IOException e) {
            throw new ChannelWriterException(e);
        }
    }
}
/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.flink.runtime.io.network.api.writer;

import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterException;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterResult;

import java.io.IOException;
import java.io.OutputStream;

/**
 * A channel writer that wraps another channel writer and wraps its exceptions.
 *
 * <p>This class is used to wrap channel writers that are used by the network layer.
 */
public class WrappingChannelWriterOutputStream extends OutputStream {

    private final ChannelWriter delegate;

    public WrappingChannelWriterOutputStream(ChannelWriter delegate) {
        this.delegate = delegate;
    }

    @Override
    public void write(int b) throws IOException {
        try {
            delegate.write(b);
        } catch (IOException e) {
            throw new ChannelWriterException(e);
        }
    }

    @Override
    public void write(byte[] b, int off, int len) throws IOException {
        try {
            delegate.write(b, off, len);
        } catch (IOException e) {
            throw new ChannelWriterException(e);
        }
    }

    @Override
    public void flush() throws IOException {
        try {
            delegate.flush();
        } catch (IOException e) {
            throw new ChannelWriterException(e);
        }
    }

    @Override
    public void close() throws IOException {
        try {
            delegate.close();
        } catch (IOException e) {
            throw new ChannelWriterException(e);
        }
    }
}
/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.flink.runtime.io.network.api.writer;

import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterException;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterResult;

import java.io.IOException;
import java.io.OutputStream;

/**
 * A channel writer that wraps another channel writer and wraps its exceptions.
 *
 * <p>This class is used to wrap channel writers that are used by the network layer.
 */
public class WrappingChannelWriterOutputStream extends OutputStream {

    private final ChannelWriter delegate;

    public WrappingChannelWriterOutputStream(ChannelWriter delegate) {
        this.delegate = delegate;
    }

    @Override
    public void write(int b) throws IOException {
        try {
            delegate.write(b);
        } catch (IOException e) {
            throw new ChannelWriterException(e);
        }
    }

    @Override
    public void write(byte[] b, int off, int len) throws IOException {
        try {
            delegate.write(b, off, len);
        } catch (IOException e) {
            throw new ChannelWriterException(e);
        }
    }

    @Override
    public void flush() throws IOException {
        try {
            delegate.flush();
        } catch (IOException e) {
            throw new ChannelWriterException(e);
        }
    }

    @Override
    public void close() throws IOException {
        try {
            delegate.close();
        } catch (IOException e) {
            throw new ChannelWriterException(e);
        }
    }
}
/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.flink.runtime.io.network.api.writer;

import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterException;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterResult;

import java.io.IOException;
import java.io.OutputStream;

/**
 * A channel writer that wraps another channel writer and wraps its exceptions.
 *
 * <p>This class is used to wrap channel writers that are used by the network layer.
 */
public class WrappingChannelWriterOutputStream extends OutputStream {

    private final ChannelWriter delegate;

    public WrappingChannelWriterOutputStream(ChannelWriter delegate) {
        this.delegate = delegate;
    }

    @Override
    public void write(int b) throws IOException {
        try {
            delegate.write(b);
        } catch (IOException e) {
            throw new ChannelWriterException(e);
        }
    }

    @Override
    public void write(byte[] b, int off, int len) throws IOException {
        try {
            delegate.write(b, off, len);
        } catch (IOException e) {
            throw new ChannelWriterException(e);
        }
    }

    @Override
    public void flush() throws IOException {
        try {
            delegate.flush();
        } catch (IOException e) {
            throw new ChannelWriterException(e);
        }
    }

    @Override
    public void close() throws IOException {
        try {
            delegate.close();
        } catch (IOException e) {
            throw new ChannelWriterException(e);
        }
    }
}
/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.flink.runtime.io.network.api.writer;

import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterException;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterResult;

import java.io.IOException;
import java.io.OutputStream;

/**
 * A channel writer that wraps another channel writer and wraps its exceptions.
 *
 * <p>This class is used to wrap channel writers that are used by the network layer.
 */
public class WrappingChannelWriterOutputStream extends OutputStream {

    private final ChannelWriter delegate;

    public WrappingChannelWriterOutputStream(ChannelWriter delegate) {
        this.delegate = delegate;
    }

    @Override
    public void write(int b) throws IOException {
        try {
            delegate.write(b);
        } catch (IOException e) {
            throw new ChannelWriterException(e);
        }
    }

    @Override
    public void write(byte[] b, int off, int len) throws IOException {
        try {
            delegate.write(b, off, len);
        } catch (IOException e) {
            throw new ChannelWriterException(e);
        }
    }

    @Override
    public void flush() throws IOException {
        try {
            delegate.flush();
        } catch (IOException e) {
            throw new ChannelWriterException(e);
        }
    }

    @Override
    public void close() throws IOException {
        try {
            delegate.close();
        } catch (IOException e) {
            throw new ChannelWriterException(e);
        }
    }
}
/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.flink.runtime.io.network.api.writer;

import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterException;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterResult;

import java.io.IOException;
import java.io.OutputStream;

/**
 * A channel writer that wraps another channel writer and wraps its exceptions.
 *
 * <p>This class is used to wrap channel writers that are used by the network layer.
 */
public class WrappingChannelWriterOutputStream extends OutputStream {

    private final ChannelWriter delegate;

    public WrappingChannelWriterOutputStream(ChannelWriter delegate) {
        this.delegate = delegate;
    }

    @Override
    public void write(int b) throws IOException {
        try {
            delegate.write(b);
        } catch (IOException e) {
            throw new ChannelWriterException(e);
        }
    }

    @Override
    public void write(byte[] b, int off, int len) throws IOException {
        try {
            delegate.write(b, off, len);
        } catch (IOException e) {
            throw new ChannelWriterException(e);
        }
    }

    @Override
    public void flush() throws IOException {
        try {
            delegate.flush();
        } catch (IOException e) {
            throw new ChannelWriterException(e);
        }
    }

    @Override
    public void close() throws IOException {
        try {
            delegate.close();
        } catch (IOException e) {
            throw new ChannelWriterException(e);
        }
    }
}
/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.flink.runtime.io.network.api.writer;

import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterException;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterResult;

import java.io.IOException;
import java.io.OutputStream;

/**
 * A channel writer that wraps another channel writer and wraps its exceptions.
 *
 * <p>This class is used to wrap channel writers that are used by the network layer.
 */
public class WrappingChannelWriterOutputStream extends OutputStream {

    private final ChannelWriter delegate;

    public WrappingChannelWriterOutputStream(ChannelWriter delegate) {
        this.delegate = delegate;
    }

    @Override
    public void write(int b) throws IOException {
        try {
            delegate.write(b);
        } catch (IOException e) {
            throw new ChannelWriterException(e);
        }
    }

    @Override
    public void write(byte[] b, int off, int len) throws IOException {
        try {
            delegate.write(b, off, len);
        } catch (IOException e) {
            throw new ChannelWriterException(e);
        }
    }

    @Override
    public void flush() throws IOException {
        try {
            delegate.flush();
        } catch (IOException e) {
            throw new ChannelWriterException(e);
        }
    }

    @Override
    public void close() throws IOException {
        try {
            delegate.close();
        } catch (IOException e) {
            throw new ChannelWriterException(e);
        }
    }
}
/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.flink.runtime.io.network.api.writer;

import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterException;
import org.apache.flink.runtime.
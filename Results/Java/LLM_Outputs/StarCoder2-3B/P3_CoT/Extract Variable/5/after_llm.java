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

import org.apache.flink.annotation.Internal;
import org.apache.flink.api.common.io.OutputFormat;
import org.apache.flink.api.common.io.OutputFormatContext;
import org.apache.flink.api.common.io.base.WriterOutput;
import org.apache.flink.api.common.io.base.WriterOutputFactory;
import org.apache.flink.api.common.typeutils.TypeSerializer;
import org.apache.flink.api.java.typeutils.ResultTypeQueryable;
import org.apache.flink.core.memory.MemorySegment;
import org.apache.flink.runtime.io.network.api.serialization.SerializationSchema;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.flink.runtime.io.network.api.writer.ChannelWriter.ChannelWriterFactoryFactoryFactoryFactoryFactory;
import org.apache.
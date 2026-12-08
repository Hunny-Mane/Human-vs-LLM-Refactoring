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

package org.apache.flink.table.planner.plan.nodes.exec.window;

import org.apache.flink.annotation.Internal;
import org.apache.flink.table.api.DataTypes;
import org.apache.flink.table.api.TableException;
import org.apache.flink.table.data.GenericRowData;
import org.apache.flink.table.data.RowData;
import org.apache.flink.table.data.binary.BinaryRowData;
import org.apache.flink.table.data.binary.BinaryStringData;
import org.apache.flink.table.data.binary.BinaryVarCharData;
import org.apache.flink.table.data.binary.BinaryVarLongData;
import org.apache.flink.table.data.binary.BinaryVarShortData;
import org.apache.flink.table.data.binary.BinaryVarStringData;
import org.apache.flink.table.data.binary.BinaryVarTimestampData;
import org.apache.flink.table.data.binary.BinaryVarTimestampWithZoneData;
import org.apache.flink.table.data.binary.BinaryVarTimeData;
import org.apache.flink.table.data.binary.BinaryVarTimeWithZoneData;
import org.apache.flink.table.data.binary.BinaryVarTinyIntData;
import org.apache.flink.table.data.binary.BinaryVarUIntData;
import org.apache.flink.table.data.binary.BinaryVarUIntWithZoneData;
import org.apache.flink.table.data.binary.BinaryVarUShortData;
import org.apache.flink.table.data.binary.BinaryVarUShortWithZoneData;
import org.apache.flink.table.data.binary.BinaryVarUTimestampData;
import org.apache.flink.table.data.binary.BinaryVarUTimestampWithZoneData;
import org.apache.flink.table.data.binary.BinaryVarUTimeData;
import org.apache.flink.table.data.binary.BinaryVarUTimeWithZoneData;
import org.apache.flink.table.data.binary.BinaryVarUVarCharData;
import org.apache.flink.table.data.binary.BinaryVarUVarLongData;
import org.apache.flink.table.data.binary.BinaryVarUVarShortData;
import org.apache.flink.table.data.binary.BinaryVarUVarStringData;
import org.apache.flink.table.data.binary.BinaryVarUVarTimestampData;
import org.apache.flink.table.data.binary.BinaryVarUVarTimestampWithZoneData;
import org.apache.flink.table.data.binary.BinaryVarUVarTimeData;
import org.apache.flink.table.data.binary.BinaryVarUVarTimeWithZoneData;
import org.apache.flink.table.data.binary.BinaryVarUVarUShortData;
import org.apache.flink.table.data.binary.BinaryVarUVarUShortWithZoneData;
import org.apache.flink.table.data.binary.BinaryVarUVarUTimestampData;
import org.apache.flink.table.data.binary.BinaryVarUVarUTimestampWithZoneData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarCharData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarLongData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarShortData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarStringData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarTimestampData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarTimestampWithZoneData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUShortData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUShortWithZoneData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarCharData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarLongData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarShortData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarStringData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarTimestampData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarTimestampWithZoneData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUShortData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUShortWithZoneData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarCharData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarLongData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarShortData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarStringData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarTimestampData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarTimestampWithZoneData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUShortData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUShortWithZoneData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarCharData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarLongData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarShortData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarStringData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarTimestampData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarTimestampWithZoneData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUShortData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUShortWithZoneData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarCharData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarLongData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarShortData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarStringData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarTimestampData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarTimestampWithZoneData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUShortData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUShortWithZoneData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarCharData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarLongData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarShortData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarStringData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarTimestampData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarTimestampWithZoneData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUShortData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUShortWithZoneData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarCharData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarLongData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarShortData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarStringData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarTimestampData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarTimestampWithZoneData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUShortData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUShortWithZoneData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUVarCharData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUVarLongData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUVarShortData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUVarStringData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUVarTimestampData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUVarTimestampWithZoneData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUShortData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUShortWithZoneData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarCharData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarLongData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarShortData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarStringData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarTimestampData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarTimestampWithZoneData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUShortData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUShortWithZoneData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarCharData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarLongData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarShortData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarStringData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarTimestampData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarTimestampWithZoneData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUShortData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUShortWithZoneData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarCharData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarLongData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarShortData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarStringData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarTimestampData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarTimestampWithZoneData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUShortData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUShortWithZoneData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarCharData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarLongData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarShortData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarStringData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarTimestampData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarTimestampWithZoneData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarCharData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarLongData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarShortData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarStringData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarTimestampData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarTimestampWithZoneData;
import org.apache.flink.table.data.binary.BinaryVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarUVarCharData;
import org.apache
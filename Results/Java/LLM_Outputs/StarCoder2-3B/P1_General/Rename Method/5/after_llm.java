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

package org.apache.flink.table.runtime.operators.window.aggregate;

import org.apache.flink.annotation.Internal;
import org.apache.flink.api.common.typeinfo.TypeInformation;
import org.apache.flink.api.java.typeutils.ResultTypeQueryable;
import org.apache.flink.table.data.GenericRowData;
import org.apache.flink.table.data.RowData;
import org.apache.flink.table.data.RowDataValueSelector;
import org.apache.flink.table.data.StringData;
import org.apache.flink.table.data.binary.BinaryRowData;
import org.apache.flink.table.data.binary.BinaryStringData;
import org.apache.flink.table.data.binary.BinaryVarCharData;
import org.apache.flink.table.data.binary.BinaryVarStringData;
import org.apache.flink.table.data.binary.BinaryVarbinaryData;
import org.apache.flink.table.data.binary.BinaryVarcharData;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilder;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV1;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV2;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV3;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV4;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV5;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV6;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV7;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV8;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV9;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV10;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV11;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV12;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV13;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV14;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV15;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV16;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV17;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV18;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV19;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV20;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV21;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV22;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV23;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV24;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV25;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV26;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV27;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV28;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV29;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV30;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV31;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV32;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV33;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV34;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV35;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV36;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV37;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV38;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV39;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV40;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV41;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV42;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV43;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV44;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV45;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV46;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV47;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV48;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV49;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV50;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV51;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV52;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV53;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV54;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV55;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV56;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV57;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV58;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV59;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV60;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV61;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV62;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV63;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV64;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV65;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV66;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV67;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV68;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV69;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV70;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV71;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV72;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV73;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV74;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV75;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV76;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV77;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV78;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV79;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV80;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV81;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV82;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV83;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV84;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV85;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV86;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV87;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV88;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV89;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV90;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV91;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV92;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV93;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV94;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV95;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV96;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV97;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV98;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV99;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV100;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV101;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV102;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV103;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV104;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV105;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV106;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV107;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV108;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV109;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV110;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV111;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV112;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV113;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV114;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV115;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV116;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV117;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV118;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV119;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV120;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV121;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV122;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV123;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV124;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV125;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV126;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV127;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV128;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV129;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV130;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV131;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV132;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV133;
import org.apache.flink.table.data.binary.BinaryVarcharData.BinaryVarcharDataBuilderV13
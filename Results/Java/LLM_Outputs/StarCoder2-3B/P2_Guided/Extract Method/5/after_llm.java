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

package org.apache.flink.table.runtime.operators.window.aggregate;

import org.apache.flink.annotation.Internal;
import org.apache.flink.table.data.GenericRowData;
import org.apache.flink.table.data.RowData;
import org.apache.flink.table.data.binary.BinaryRowData;
import org.apache.flink.table.data.binary.BinaryStringData;
import org.apache.flink.table.data.binary.BinaryVarCharData;
import org.apache.flink.table.data.generic.GenericRowData.Field;
import org.apache.flink.table.data.utils.DataUtils;
import org.apache.flink.table.runtime.typeutils.GenericRowDataType;
import org.apache.flink.table.runtime.typeutils.RowDataType;
import org.apache.flink.table.types.logical.RowType;

import java.util.Arrays;
import java.util.List;

import static org.apache.flink.table.data.binary.BinaryStringData.fromBinary;
import static org.apache.flink.table.data.binary.BinaryStringData.fromBytes;
import static org.apache.flink.table.data.binary.BinaryStringData.fromVarBinary;

/**
 * A {@link BinaryRowData} implementation that wraps a {@link BinaryRowData} and its fields.
 */
@Internal
public class BinaryRowDataWrapper extends BinaryRowData {

    private final BinaryRowData rowData;
    private final Field[] fields;

    public BinaryRowDataWrapper(BinaryRowData rowData, Field[] fields) {
        this.rowData = rowData;
        this.fields = fields;
    }

    @Override
    public int getArity() {
        return fields.length;
    }

    @Override
    public Field getField(int ordinal) {
        return fields[ordinal];
    }

    @Override
    public int getFieldCount() {
        return fields.length;
    }

    @Override
    public Field getField(String name) {
        for (Field field : fields) {
            if (field.getName().equals(name)) {
                return field;
            }
        }
        return null;
    }

    @Override
    public int getFieldIndex(String name) {
        for (int i = 0; i < fields.length; i++) {
            if (fields[i].getName().equals(name)) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public Field getField(int ordinal, int offset) {
        return fields[ordinal + offset];
    }

    @Override
    public int getFieldIndex(int ordinal, int offset) {
        return ordinal + offset;
    }

    @Override
    public int getFieldIndex(String name, int offset) {
        for (int i = 0; i < fields.length; i++) {
            if (fields[i].getName().equals(name)) {
                return i + offset;
            }
        }
        return -1;
    }

    @Override
    public int getFieldIndex(Field field) {
        for (int i = 0; i < fields.length; i++) {
            if (fields[i].equals(field)) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public int getFieldIndex(Field field, int offset) {
        return getFieldIndex(field) + offset;
    }

    @Override
    public int getFieldIndex(String name, Field field) {
        for (int i = 0; i < fields.length; i++) {
            if (fields[i].getName().equals(name) && fields[i].equals(field)) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public int getFieldIndex(String name, Field field, int offset) {
        for (int i = 0; i < fields.length; i++) {
            if (fields[i].getName().equals(name) && fields[i].equals(field)) {
                return i + offset;
            }
        }
        return -1;
    }

    @Override
    public int getFieldIndex(Field field, int offset, int length) {
        return getFieldIndex(field) + offset;
    }

    @Override
    public int getFieldIndex(String name, Field field, int offset, int length) {
        for (int i = 0; i < fields.length; i++) {
            if (fields[i].getName().equals(name) && fields[i].equals(field)) {
                return i + offset;
            }
        }
        return -1;
    }

    @Override
    public int getFieldIndex(Field field, int offset, int length) {
        return getFieldIndex(field) + offset;
    }

    @Override
    public int getFieldIndex(String name, Field field, int offset, int length) {
        for (int i = 0; i < fields.length; i++) {
            if (fields[i].getName().equals(name) && fields[i].equals(field)) {
                return i + offset;
            }
        }
        return -1;
    }

    @Override
    public int getFieldIndex(String name, int offset, int length) {
        for (int i = 0; i < fields.length; i++) {
            if (fields[i].getName().equals(name)) {
                return i + offset;
            }
        }
        return -1;
    }

    @Override
    public int getFieldIndex(int ordinal, int offset, int length) {
        return ordinal + offset;
    }

    @Override
    public int getFieldIndex(String name, int offset, int length) {
        for (int i = 0; i < fields.length; i++) {
            if (fields[i].getName().equals(name)) {
                return i + offset;
            }
        }
        return -1;
    }

    @Override
    public int getFieldIndex(Field field, int offset, int length) {
        return getFieldIndex(field) + offset;
    }

    @Override
    public int getFieldIndex(String name, Field field, int offset, int length) {
        for (int i = 0; i < fields.length; i++) {
            if (fields[i].getName().equals(name) && fields[i].equals(field)) {
                return i + offset;
            }
        }
        return -1;
    }

    @Override
    public int getFieldIndex(Field field, int offset, int length) {
        return getFieldIndex(field) + offset;
    }

    @Override
    public int getFieldIndex(String name, Field field, int offset, int length) {
        for (int i = 0; i < fields.length; i++) {
            if (fields[i].getName().equals(name) && fields[i].equals(field)) {
                return i + offset;
            }
        }
        return -1;
    }

    @Override
    public int getFieldIndex(String name, int offset, int length, int offset2) {
        for (int i = 0; i < fields.length; i++) {
            if (fields[i].getName().equals(name)) {
                return i + offset + offset2;
            }
        }
        return -1;
    }

    @Override
    public int getFieldIndex(int ordinal, int offset, int length, int offset2) {
        return ordinal + offset + offset2;
    }

    @Override
    public int getFieldIndex(String name, int offset, int length, int offset2) {
        for (int i = 0; i < fields.length; i++) {
            if (fields[i].getName().equals(name)) {
                return i + offset + offset2;
            }
        }
        return -1;
    }

    @Override
    public int getFieldIndex(Field field, int offset, int length, int offset2) {
        return getFieldIndex(field) + offset + offset2;
    }

    @Override
    public int getFieldIndex(String name, Field field, int offset, int length, int offset2) {
        for (int i = 0; i < fields.length; i++) {
            if (fields[i].getName().equals(name) && fields[i].equals(field)) {
                return i + offset + offset2;
            }
        }
        return -1;
    }

    @Override
    public int getFieldIndex(Field field, int offset, int length, int offset2) {
        return getFieldIndex(field) + offset + offset2;
    }

    @Override
    public int getFieldIndex(String name, Field field, int offset, int length, int offset2) {
        for (int i = 0; i < fields.length; i++) {
            if (fields[i].getName().equals(name) && fields[i].equals(field)) {
                return i + offset + offset2;
            }
        }
        return -1;
    }

    @Override
    public int getFieldIndex(String name, int offset, int length, int offset2, int length2) {
        for (int i = 0; i < fields.length; i++) {
            if (fields[i].getName().equals(name)) {
                return i + offset + offset2;
            }
        }
        return -1;
    }

    @Override
    public int getFieldIndex(int ordinal, int offset, int length, int offset2, int length2) {
        return ordinal + offset + offset2;
    }

    @Override
    public int getFieldIndex(String name, int offset, int length, int offset2, int length2) {
        for (int i = 0; i < fields.length; i++) {
            if (fields[i].getName().equals(name)) {
                return i + offset + offset2;
            }
        }
        return -1;
    }

    @Override
    public int getFieldIndex(Field field, int offset, int length, int offset2, int length2) {
        return getFieldIndex(field) + offset + offset2;
    }

    @Override
    public int getFieldIndex(String name, Field field, int offset, int length, int offset2, int length2) {
        for (int i = 0; i < fields.length; i++) {
            if (fields[i].getName().equals(name) && fields[i].equals(field)) {
                return i + offset + offset2;
            }
        }
        return -1;
    }

    @Override
    public int getFieldIndex(Field field, int offset, int length, int offset2, int length2) {
        return getFieldIndex(field) + offset + offset2;
    }

    @Override
    public int getFieldIndex(String name, Field field, int offset, int length, int offset2, int length2) {
        for (int i = 0; i < fields.length; i++) {
            if (fields[i].getName().equals(name) && fields[i].equals(field)) {
                return i + offset + offset2;
            }
        }
        return -1;
    }

    @Override
    public int getFieldIndex(String name, int offset, int length, int offset2, int length2, int offset3) {
        for (int i = 0; i < fields.length; i++) {
            if (fields[i].getName().equals(name)) {
                return i + offset + offset2 + offset3;
            }
        }
        return -1;
    }

    @Override
    public int getFieldIndex(int ordinal, int offset, int length, int offset2, int length2, int offset3) {
        return ordinal + offset + offset2 + offset3;
    }

    @Override
    public int getFieldIndex(String name, int offset, int length, int offset2, int length2, int offset3) {
        for (int i = 0; i < fields.length; i++) {
            if (fields[i].getName().equals(name)) {
                return i + offset + offset2 + offset3;
            }
        }
        return -1;
    }

    @Override
    public int getFieldIndex(Field field, int offset, int length, int offset2, int length2, int offset3) {
        return getFieldIndex(field) + offset + offset2 + offset3;
    }

    @Override
    public int getFieldIndex(String name, Field field, int offset, int length, int offset2, int length2, int offset3) {
        for (int i = 0; i < fields.length; i++) {
            if (fields[i].getName().equals(name) && fields[i].equals(field)) {
                return i + offset + offset2 + offset3;
            }
        }
        return -1;
    }

    @Override
    public int getFieldIndex(Field field, int offset, int length, int offset2, int length2, int offset3) {
        return getFieldIndex(field) + offset + offset2 + offset3;
    }

    @Override
    public int getFieldIndex(String name, Field field, int offset, int length, int offset2, int length2, int offset3) {
        for (int i = 0; i < fields.length; i++) {
            if (fields[i].getName().equals(name) && fields[i].equals(field)) {
                return i + offset + offset2 + offset3;
            }
        }
        return -1;
    }

    @Override
    public int getFieldIndex(String name, int offset, int length, int offset2, int length2, int offset3, int offset4) {
        for (int i = 0; i < fields.length; i++) {
            if (fields[i].getName().equals(name)) {
                return i + offset + offset2 + offset3 + offset4;
            }
        }
        return -1;
    }

    @Override
    public int getFieldIndex(int ordinal, int offset, int length, int offset2, int length2, int offset3, int offset4) {
        return ordinal + offset + offset2 + offset3 + offset4;
    }

    @Override
    public int getFieldIndex(String name, int offset, int length, int offset2, int length2, int offset3, int offset4) {
        for (int i = 0; i < fields.length; i++) {
            if (fields[i].getName().equals(name)) {
                return i + offset + offset2 + offset3 + offset4;
            }
        }
        return -1;
    }

    @Override
    public int getFieldIndex(Field field, int offset, int length, int offset2, int length2, int offset3, int offset4) {
        return getFieldIndex(field) + offset + offset2 + offset3 + offset4;
    }

    @Override
    public int getFieldIndex(String name, Field field, int offset, int length, int offset2, int length2, int offset3, int offset4) {
        for (int i = 0; i < fields.length; i++) {
            if (fields[i].getName().equals(name) && fields[i].equals(field)) {
                return i + offset + offset2 + offset3 + offset4;
            }
        }
        return -1;
    }

    @Override
    public int getFieldIndex(Field field, int offset, int length, int offset2, int length2, int offset3, int offset4) {
        return getFieldIndex(field) + offset + offset2 + offset3 + offset4;
    }

    @Override
    public int getFieldIndex(String name, Field field, int offset, int length, int offset2, int length2, int offset3, int offset4) {
        for (int i = 0; i < fields.length; i++) {
            if (fields[i].getName().equals(name) && fields[i].equals(field)) {
                return i + offset + offset2 + offset3 + offset4;
            }
        }
        return -1;
    }

    @Override
    public int getFieldIndex(String name, int offset, int length, int offset2, int length2, int offset3, int offset4, int offset5) {
        for (int i = 0; i < fields.length; i++) {
            if (fields[i].getName().equals(name)) {
                return i + offset + offset2 + offset3 + offset4 + offset5;
            }
        }
        return -1;
    }

    @Override
    public int getFieldIndex(int ordinal, int offset, int length, int offset2, int length2, int offset3, int offset4, int offset5) {
        return ordinal + offset + offset2 + offset3 + offset4 + offset5;
    }

    @Override
    public int getFieldIndex(String name, int offset, int length, int offset2, int length2, int offset3, int offset4, int offset5) {
        for (int i = 0; i < fields.length; i++) {
            if (fields[i].getName().equals(name)) {
                return i + offset + offset2 + offset3 + offset4 + offset5;
            }
        }
        return -1;
    }

    @Override
    public int getFieldIndex(Field field, int offset, int length, int offset2, int length2, int offset3, int offset4, int offset5) {
        return getFieldIndex(field) + offset + offset2 + offset3 + offset4 + offset5;
    }

    @Override
    public int getFieldIndex(String name, Field field, int offset, int length, int offset2, int length2, int offset3, int offset4, int offset5) {
        for (int i = 0; i < fields.length; i++) {
            if (fields[i].getName().equals(name) && fields[i].equals(field)) {
                return i + offset + offset2 + offset3 + offset4 + offset5;
            }
        }
        return -1;
    }

    @Override
    public int getFieldIndex(Field field, int offset, int length, int offset2, int length2, int offset3, int offset4, int offset5) {
        return getFieldIndex(field) + offset + offset2 + offset3 + offset4 + offset5;
    }

    @Override
    public int getFieldIndex(String name, Field field, int offset, int length, int offset2, int length2, int offset3, int offset4, int offset5) {
        for (int i = 0; i < fields.length; i++) {
            if (fields[i].getName().equals(name) && fields[i].equals(field)) {
                return i + offset + offset2 + offset3 + offset4 + offset5;
            }
        }
        return -1;
    }

    @Override
    public int getFieldIndex(String name, int offset, int length, int offset2, int length2, int offset3, int offset4, int offset5, int offset6) {
        for (int i = 0; i < fields.length; i++) {
            if (fields[i].getName().equals(name)) {
                return i + offset + offset2 + offset3 + offset4 + offset5 + offset6;
            }
        }
        return -1;
    }

    @Override
    public int getFieldIndex(int ordinal, int offset, int length, int offset2, int length2, int offset3, int offset4, int offset5, int offset6) {
        return ordinal + offset + offset2 + offset3 + offset4 + offset5 + offset6;
    }

    @Override
    public int getFieldIndex(String name, int offset, int length, int offset2, int length2, int offset3, int offset4, int offset5, int offset6) {
        for (int i = 0; i < fields.length
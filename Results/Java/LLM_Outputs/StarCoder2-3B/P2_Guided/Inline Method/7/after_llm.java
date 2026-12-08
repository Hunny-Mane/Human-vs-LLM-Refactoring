t.getJavaTypeClass(), 0 ).getClass();
                final Object[] objects = javaTypeDescriptor.unwrap( value, arrayClass, options );
                final String arrayTypeName = typeName( options ).toUpperCase(Locale.ROOT);

                final OracleConnection oracleConnection = options.getSession()
                       .getJdbcCoordinator().getLogicalConnection().getPhysicalConnection()
                       .unwrap( OracleConnection.class );
                try {
                    return oracleConnection.createOracleArray( arrayTypeName, objects );
                } catch (Exception e) {
                    throw new HibernateException( "Couldn't create a java.sql.Array", e );
                }
            }
        };
    }

    @Override
    public <X> ValueExtractor<X> getExtractor(final JavaType<X> javaTypeDescriptor) {
        return new BasicExtractor<>( javaTypeDescriptor, this ) {
            @Override
            protected X doExtract(ResultSet rs, int paramIndex, WrapperOptions options) throws SQLException {
                return javaTypeDescriptor.wrap( rs.getArray( paramIndex ), options );
            }

            @Override
            protected X doExtract(CallableStatement statement, int index, WrapperOptions options) throws SQLException {
                return javaTypeDescriptor.wrap( statement.getArray( index ), options );
            }

            @Override
            protected X doExtract(CallableStatement statement, String name, WrapperOptions options) throws SQLException {
                return javaTypeDescriptor.wrap( statement.getArray( name ), options );
            }
        };
    }

    static String getTypeName(WrapperOptions options, BasicPluralJavaType<?> containerJavaType) {
        Dialect dialect = options.getSessionFactory().getJdbcServices().getDialect();
        return getTypeName( containerJavaType.getElementJavaType(), dialect );
    }

    static String getTypeName(JavaType<?> elementJavaType, Dialect dialect) {
        return dialect.getArrayTypeName(
                elementJavaType.getJavaTypeClass().getSimpleName(),
                null, // not needed by OracleDialect.getArrayTypeName(),
                null // not needed by OracleDialect.getArrayTypeName()
        );
    }

    @Override
    public void addAuxiliaryDatabaseObjects(
            JavaType<?> javaType,
            Size columnSize,
            Database database,
            TypeConfiguration typeConfiguration) {
        final Dialect dialect = database.getDialect();
        final BasicPluralJavaType<?> pluralJavaType = (BasicPluralJavaType<?>) javaType;
        final JavaType<?> elementJavaType = pluralJavaType.getElementJavaType();
        final String arrayTypeName = typeName == null? getTypeName( elementJavaType, dialect ) : typeName;
        final String elementType =
                typeConfiguration.getDdlTypeRegistry().getTypeName(
                        getElementJdbcType().getDdlTypeCode(),
                        dialect.getSizeStrategy().resolveSize(
                                getElementJdbcType(),
                                elementJavaType,
                                columnSize.getPrecision(),
                                columnSize.getScale(),
                                columnSize.getLength()
                        ),
                        new BasicTypeImpl<>( elementJavaType, getElementJdbcType() )
                );
        database.addAuxiliaryDatabaseObject(
                new NamedAuxiliaryDatabaseObject(
                        arrayTypeName,
                        database.getDefaultNamespace(),
                        getCreateArrayTypeCommand( arrayTypeName, elementType ),
                        new String[] { "drop type " + arrayTypeName + " force" },
                        emptySet(),
                        true
                )
        );
    }

    String[] getCreateArrayTypeCommand(String arrayTypeName, String elementType) {
        return new String[]{
                "create or replace type " + arrayTypeName
                        + " as table of " + elementType
        };
    }

    @Override
    public String getExtraCreateTableInfo(JavaType<?> javaType, String columnName, String tableName, Database database) {
        final Dialect dialect = database.getDialect();
        final BasicPluralJavaType<?> pluralJavaType = (BasicPluralJavaType<?>) javaType;
        String elementTypeName = getTypeName( pluralJavaType.getElementJavaType(), dialect );
        return " nested table " + columnName + " store as \"" + truncate(
                tableName + " " + columnName + " " + elementTypeName,
                dialect.getMaxIdentifierLength()
        ) + "\"";
    }

    @Override
    public String getFriendlyName() {
        return typeName;
    }

    @Override
    public String toString() {
        return "OracleArrayTypeDescriptor(" + typeName + ")";
    }
}
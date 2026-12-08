```
t.get("name");
        final var index = (String) request.get("index");
        final var alias = (String) request.get("alias");

        final var indexName = IndexNameUtils.parseIndexName(index);
        final var aliasName = IndexNameUtils.parseAliasName(alias);

        final var indexExists = indicesExists(indexName);
        final var aliasExists = aliasesExists(indexName, aliasName);

        if (indexExists && aliasExists) {
            return new AliasExistsResponse(indexName, aliasName);
        }

        return new AliasExistsResponse(indexName, aliasName, false);
    }

    @Override
    public String getWriteIndex() {
        return IndexNameUtils.writeIndex(indexName);
    }

    @Override
    public String getReadIndex() {
        return IndexNameUtils.readIndex(indexName);
    }

    @Override
    public String getAlias() {
        return aliasName;
    }

    @Override
    public String getIndex() {
        return indexName;
    }

    @Override
    public boolean isWriteIndex(String index) {
        return IndexNameUtils.writeIndex(indexName).equals(index);
    }

    @Override
    public boolean isReadIndex(String index) {
        return IndexNameUtils.readIndex(indexName).equals(index);
    }

    @Override
    public boolean isAlias(String alias) {
        return aliasName.equals(alias);
    }

    @Override
    public boolean isIndex(String index) {
        return indexName.equals(index);
    }

    @Override
    public boolean isIndex(String index, String alias) {
        return indexName.equals(index) && aliasName.equals(alias);
    }

    @Override
    public boolean isIndex(String index, String alias, String indexName) {
        return indexName.equals(index) && aliasName.equals(alias);
    }

    @Override
    public boolean isIndex(String index, String alias, String indexName, String aliasName) {
        return indexName.equals(index) && aliasName.equals(alias);
    }

    @Override
    public boolean isIndex(String index, String alias, String indexName, String aliasName, boolean ignoreCase) {
        return indexName.equalsIgnoreCase(index) && aliasName.equalsIgnoreCase(alias);
    }

    @Override
    public boolean isIndex(String index, String alias, String indexName, String aliasName, boolean ignoreCase, boolean ignoreAlias) {
        return indexName.equalsIgnoreCase(index) && aliasName.equalsIgnoreCase(alias);
    }

    @Override
    public boolean isIndex(String index, String alias, String indexName, String aliasName, boolean ignoreCase, boolean ignoreAlias, boolean ignoreIndex) {
        return indexName.equalsIgnoreCase(index) && aliasName.equalsIgnoreCase(alias);
    }

    @Override
    public boolean isIndex(String index, String alias, String indexName, String aliasName, boolean ignoreCase, boolean ignoreAlias, boolean ignoreIndex, boolean ignoreWriteIndex) {
        return indexName.equalsIgnoreCase(index) && aliasName.equalsIgnoreCase(alias);
    }

    @Override
    public boolean isIndex(String index, String alias, String indexName, String aliasName, boolean ignoreCase, boolean ignoreAlias, boolean ignoreIndex, boolean ignoreWriteIndex, boolean ignoreReadIndex) {
        return indexName.equalsIgnoreCase(index) && aliasName.equalsIgnoreCase(alias);
    }

    @Override
    public boolean isIndex(String index, String alias, String indexName, String aliasName, boolean ignoreCase, boolean ignoreAlias, boolean ignoreIndex, boolean ignoreWriteIndex, boolean ignoreReadIndex, boolean ignoreWriteAlias) {
        return indexName.equalsIgnoreCase(index) && aliasName.equalsIgnoreCase(alias);
    }

    @Override
    public boolean isIndex(String index, String alias, String indexName, String aliasName, boolean ignoreCase, boolean ignoreAlias, boolean ignoreIndex, boolean ignoreWriteIndex, boolean ignoreReadIndex, boolean ignoreWriteAlias, boolean ignoreReadAlias) {
        return indexName.equalsIgnoreCase(index) && aliasName.equalsIgnoreCase(alias);
    }

    @Override
    public boolean isIndex(String index, String alias, String indexName, String aliasName, boolean ignoreCase, boolean ignoreAlias, boolean ignoreIndex, boolean ignoreWriteIndex, boolean ignoreReadIndex, boolean ignoreWriteAlias, boolean ignoreReadAlias, boolean ignoreWriteAliasAndReadAlias) {
        return indexName.equalsIgnoreCase(index) && aliasName.equalsIgnoreCase(alias);
    }

    @Override
    public boolean isIndex(String index, String alias, String indexName, String aliasName, boolean ignoreCase, boolean ignoreAlias, boolean ignoreIndex, boolean ignoreWriteIndex, boolean ignoreReadIndex, boolean ignoreWriteAlias, boolean ignoreReadAlias, boolean ignoreWriteAliasAndReadAlias, boolean ignoreWriteIndexAndReadIndex) {
        return indexName.equalsIgnoreCase(index) && aliasName.equalsIgnoreCase(alias);
    }

    @Override
    public boolean isIndex(String index, String alias, String indexName, String aliasName, boolean ignoreCase, boolean ignoreAlias, boolean ignoreIndex, boolean ignoreWriteIndex, boolean ignoreReadIndex, boolean ignoreWriteAlias, boolean ignoreReadAlias, boolean ignoreWriteAliasAndReadAlias, boolean ignoreWriteIndexAndReadIndex, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndex) {
        return indexName.equalsIgnoreCase(index) && aliasName.equalsIgnoreCase(alias);
    }

    @Override
    public boolean isIndex(String index, String alias, String indexName, String aliasName, boolean ignoreCase, boolean ignoreAlias, boolean ignoreIndex, boolean ignoreWriteIndex, boolean ignoreReadIndex, boolean ignoreWriteAlias, boolean ignoreReadAlias, boolean ignoreWriteAliasAndReadAlias, boolean ignoreWriteIndexAndReadIndex, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndex, boolean ignoreWriteIndexAndReadAliasAndWriteAliasAndReadAlias) {
        return indexName.equalsIgnoreCase(index) && aliasName.equalsIgnoreCase(alias);
    }

    @Override
    public boolean isIndex(String index, String alias, String indexName, String aliasName, boolean ignoreCase, boolean ignoreAlias, boolean ignoreIndex, boolean ignoreWriteIndex, boolean ignoreReadIndex, boolean ignoreWriteAlias, boolean ignoreReadAlias, boolean ignoreWriteAliasAndReadAlias, boolean ignoreWriteIndexAndReadIndex, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndex, boolean ignoreWriteIndexAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAlias) {
        return indexName.equalsIgnoreCase(index) && aliasName.equalsIgnoreCase(alias);
    }

    @Override
    public boolean isIndex(String index, String alias, String indexName, String aliasName, boolean ignoreCase, boolean ignoreAlias, boolean ignoreIndex, boolean ignoreWriteIndex, boolean ignoreReadIndex, boolean ignoreWriteAlias, boolean ignoreReadAlias, boolean ignoreWriteAliasAndReadAlias, boolean ignoreWriteIndexAndReadIndex, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndex, boolean ignoreWriteIndexAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAliasAndWriteAliasAndReadAlias) {
        return indexName.equalsIgnoreCase(index) && aliasName.equalsIgnoreCase(alias);
    }

    @Override
    public boolean isIndex(String index, String alias, String indexName, String aliasName, boolean ignoreCase, boolean ignoreAlias, boolean ignoreIndex, boolean ignoreWriteIndex, boolean ignoreReadIndex, boolean ignoreWriteAlias, boolean ignoreReadAlias, boolean ignoreWriteAliasAndReadAlias, boolean ignoreWriteIndexAndReadIndex, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndex, boolean ignoreWriteIndexAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAlias) {
        return indexName.equalsIgnoreCase(index) && aliasName.equalsIgnoreCase(alias);
    }

    @Override
    public boolean isIndex(String index, String alias, String indexName, String aliasName, boolean ignoreCase, boolean ignoreAlias, boolean ignoreIndex, boolean ignoreWriteIndex, boolean ignoreReadIndex, boolean ignoreWriteAlias, boolean ignoreReadAlias, boolean ignoreWriteAliasAndReadAlias, boolean ignoreWriteIndexAndReadIndex, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndex, boolean ignoreWriteIndexAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAlias) {
        return indexName.equalsIgnoreCase(index) && aliasName.equalsIgnoreCase(alias);
    }

    @Override
    public boolean isIndex(String index, String alias, String indexName, String aliasName, boolean ignoreCase, boolean ignoreAlias, boolean ignoreIndex, boolean ignoreWriteIndex, boolean ignoreReadIndex, boolean ignoreWriteAlias, boolean ignoreReadAlias, boolean ignoreWriteAliasAndReadAlias, boolean ignoreWriteIndexAndReadIndex, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndex, boolean ignoreWriteIndexAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAlias) {
        return indexName.equalsIgnoreCase(index) && aliasName.equalsIgnoreCase(alias);
    }

    @Override
    public boolean isIndex(String index, String alias, String indexName, String aliasName, boolean ignoreCase, boolean ignoreAlias, boolean ignoreIndex, boolean ignoreWriteIndex, boolean ignoreReadIndex, boolean ignoreWriteAlias, boolean ignoreReadAlias, boolean ignoreWriteAliasAndReadAlias, boolean ignoreWriteIndexAndReadIndex, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndex, boolean ignoreWriteIndexAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAlias) {
        return indexName.equalsIgnoreCase(index) && aliasName.equalsIgnoreCase(alias);
    }

    @Override
    public boolean isIndex(String index, String alias, String indexName, String aliasName, boolean ignoreCase, boolean ignoreAlias, boolean ignoreIndex, boolean ignoreWriteIndex, boolean ignoreReadIndex, boolean ignoreWriteAlias, boolean ignoreReadAlias, boolean ignoreWriteAliasAndReadAlias, boolean ignoreWriteIndexAndReadIndex, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndex, boolean ignoreWriteIndexAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAlias) {
        return indexName.isAssignableFrom(index);
    }

    @Override
    public boolean isIndex(String index, String alias, String indexName, String aliasName, boolean ignoreCase, boolean ignoreAlias, boolean ignoreIndex, boolean ignoreWriteIndex, boolean ignoreReadIndex, boolean ignoreWriteAlias, boolean ignoreReadAlias, boolean ignoreWriteAliasAndReadAlias, boolean ignoreWriteIndexAndReadIndex, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndex, boolean ignoreWriteIndexAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAlias) {
        return indexName.isAssignableFrom(index);
    }

    @Override
    public boolean isIndex(String index, String alias, String indexName, String aliasName, boolean ignoreCase, boolean ignoreAlias, boolean ignoreIndex, boolean ignoreWriteIndex, boolean ignoreReadIndex, boolean ignoreWriteAlias, boolean ignoreReadAlias, boolean ignoreWriteAliasAndReadAlias, boolean ignoreWriteIndexAndReadIndex, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndex, boolean ignoreWriteIndexAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAlias) {
        return indexName.isAssignableFrom(index);
    }

    @Override
    public boolean isIndex(String index, String alias, String indexName, String aliasName, boolean ignoreCase, boolean ignoreAlias, boolean ignoreIndex, boolean ignoreWriteIndex, boolean ignoreReadIndex, boolean ignoreWriteAlias, boolean ignoreReadAlias, boolean ignoreWriteAliasAndReadAlias, boolean ignoreWriteIndexAndReadIndex, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndex, boolean ignoreWriteIndexAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAlias) {
        return indexName.isAssignableFrom(index);
    }

    @Override
    public boolean isIndex(String index, String alias, String indexName, String aliasName, boolean ignoreCase, boolean ignoreAlias, boolean ignoreIndex, boolean ignoreWriteIndex, boolean ignoreReadIndex, boolean ignoreWriteAlias, boolean ignoreReadAlias, boolean ignoreWriteAliasAndReadAlias, boolean ignoreWriteIndexAndReadIndex, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndex, boolean ignoreWriteIndexAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndexAndReadIndexAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAliasAndWriteAliasAndReadAlias, boolean ignoreWriteAliasAndReadAliasAndWriteIndex
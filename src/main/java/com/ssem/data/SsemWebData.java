package com.ssem.data;

import com.ssem.adm.Admin;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SsemWebData implements DatabaseMetaData {

    private final AdminClient admin;
    private final SsemWebConnection connection;
    static boolean isInit = false;

    public SsemWebData(AdminClient admin, SsemWebConnection connection) {
        this.admin = admin;
        this.connection = connection;
    }

    // ==========================================================
    // [★ 핵심 1] 테이블 목록 조회
    // ==========================================================
    @Override
    public ResultSet getTables(String catalog, String schemaPattern, String tableNamePattern, String[] types) throws SQLException {
//        Log.d("catalog: " + catalog + ", schemaPattern: " + schemaPattern + ", tableNamePattern: " + tableNamePattern);
        String query = "SELECT DISTINCT TABLE_NAME FROM information_schema.TABLES WHERE TABLE_SCHEMA = DATABASE() ORDER BY TABLE_NAME";
        String currentCatalog = (catalog != null && !catalog.isEmpty()) ? catalog : connection.getCatalog();
        List<Map<String, Object>> rawRows = admin.getMetaData(currentCatalog, query);
        List<Map<String, Object>> jdbcRows = new ArrayList<>();
        for (Map<String, Object> row : rawRows) {
            Object name = row.get("TABLE_NAME") != null ? row.get("TABLE_NAME") : row.get("table_name");
            Map<String, Object> r = new java.util.LinkedHashMap<>();
            r.put("TABLE_CAT", currentCatalog);
            r.put("TABLE_SCHEM", null);
            r.put("TABLE_NAME", name != null ? String.valueOf(name) : "");
            r.put("TABLE_TYPE", "TABLE");
            r.put("REMARKS", "");
            jdbcRows.add(r);
        }
        return new SsemWebResultSet(jdbcRows);
    }

    // ==========================================================
    // [★ 핵심 2] 컬럼 상세 정보 조회 (자동완성의 본체)
    // ==========================================================
    @Override
    public ResultSet getColumns(String catalog, String schemaPattern, String tableNamePattern, String columnNamePattern) throws SQLException {
//        Log.d("catalog: " + catalog + ", schemaPattern: " + schemaPattern + ", tableNamePattern: " + tableNamePattern + ", columnNamePattern: " + columnNamePattern);
        String query = "SELECT TABLE_NAME, COLUMN_NAME, DATA_TYPE, COLUMN_TYPE, IS_NULLABLE, " +
                       "COLUMN_DEFAULT, ORDINAL_POSITION, COLUMN_COMMENT " +
                       "FROM information_schema.COLUMNS " +
                       "WHERE TABLE_SCHEMA = DATABASE()";
        schemaPattern = admin.getSchemas().get(0);
        if (tableNamePattern != null && !tableNamePattern.equals("%")) {
            query += " AND TABLE_NAME = '" + tableNamePattern + "'";
        }
        query += " ORDER BY TABLE_NAME, ORDINAL_POSITION";

        List<Map<String, Object>> rawRows = admin.getMetaData(schemaPattern, query);
        List<Map<String, Object>> jdbcRows = new ArrayList<>();
        for (Map<String, Object> row : rawRows) {
            String typeName = getString(row, "DATA_TYPE", "data_type", "varchar");
            String isNullableRaw = getString(row, "IS_NULLABLE", "is_nullable", "YES");
            Object ordPos = row.get("ORDINAL_POSITION") != null ? row.get("ORDINAL_POSITION") : row.get("ordinal_position");
            Map<String, Object> r = new java.util.LinkedHashMap<>();
            r.put("TABLE_CAT", catalog);
            r.put("TABLE_SCHEM", null);
            r.put("TABLE_NAME", getString(row, "TABLE_NAME", "table_name", ""));
            r.put("COLUMN_NAME", getString(row, "COLUMN_NAME", "column_name", ""));
            r.put("DATA_TYPE", sqlTypeToInt(typeName));
            r.put("TYPE_NAME", typeName);
            r.put("COLUMN_SIZE", 255);
            r.put("BUFFER_LENGTH", 0);
            r.put("DECIMAL_DIGITS", 0);
            r.put("NUM_PREC_RADIX", 10);
            r.put("NULLABLE", "YES".equalsIgnoreCase(isNullableRaw) ? 1 : 0);
            r.put("REMARKS", getString(row, "COLUMN_COMMENT", "column_comment", ""));
            r.put("COLUMN_DEF", row.get("COLUMN_DEFAULT") != null ? row.get("COLUMN_DEFAULT") : row.get("column_default"));
            r.put("SQL_DATA_TYPE", 0);
            r.put("SQL_DATETIME_SUB", 0);
            r.put("CHAR_OCTET_LENGTH", 255);
            r.put("ORDINAL_POSITION", ordPos instanceof Number ? ((Number) ordPos).intValue() : 0);
            r.put("IS_NULLABLE", "YES".equalsIgnoreCase(isNullableRaw) ? "YES" : "NO");
            r.put("SCOPE_CATALOG", null);
            r.put("SCOPE_SCHEMA", null);
            r.put("SCOPE_TABLE", null);
            r.put("SOURCE_DATA_TYPE", (short) 0);
            r.put("IS_AUTOINCREMENT", "NO");
            r.put("IS_GENERATEDCOLUMN", "NO");
            jdbcRows.add(r);
        }
        return new SsemWebResultSet(jdbcRows);
    }

    /* ==========================================================
       [나머지 무시 구간]
       아래 메서드들은 DataGrip이 동작하는 데 큰 영향을 주지 않는 정보성 메서드입니다.
       빈 값이나 기본값으로 채워두시면 됩니다.
       ========================================================== */

    @Override
    public String getDatabaseProductName() throws SQLException { return "MariaDB"; }

    @Override
    public String getDatabaseProductVersion() throws SQLException { return "10.6.0-MariaDB"; }

    @Override
    public String getDriverName() throws SQLException {
        return "MariaDB Connector/J";
    }

    @Override
    public String getDriverVersion() throws SQLException { return "3.3.3"; }

    @Override
    public String getIdentifierQuoteString() throws SQLException { return "`"; } // MySQL 스타일 따옴표

    // ... (이후 200여개의 나머지 메서드는 Alt+Enter로 자동생성 후 방치)

    @Override
    public boolean allProceduresAreCallable() throws SQLException {
        return false;
    }

    @Override
    public boolean allTablesAreSelectable() throws SQLException {
        return true;
    }

    @Override
    public String getURL() throws SQLException {
        return "";
    }

    @Override
    public String getUserName() throws SQLException {
        return "";
    }

    @Override
    public boolean isReadOnly() throws SQLException {
        return false;
    }

    @Override
    public boolean nullsAreSortedHigh() throws SQLException {
        return false;
    }

    @Override
    public boolean nullsAreSortedLow() throws SQLException {
        return false;
    }

    @Override
    public boolean nullsAreSortedAtStart() throws SQLException {
        return false;
    }

    @Override
    public boolean nullsAreSortedAtEnd() throws SQLException {
        return false;
    }

    @Override
    public int getDriverMajorVersion() {
        return 0;
    }

    @Override
    public int getDriverMinorVersion() {
        return 0;
    }

    @Override
    public boolean usesLocalFiles() throws SQLException {
        return false;
    }

    @Override
    public boolean usesLocalFilePerTable() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsMixedCaseIdentifiers() throws SQLException {
        return false;
    }

    @Override
    public boolean storesUpperCaseIdentifiers() throws SQLException {
        return false;
    }

    @Override
    public boolean storesLowerCaseIdentifiers() throws SQLException {
        return false;
    }

    @Override
    public boolean storesMixedCaseIdentifiers() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsMixedCaseQuotedIdentifiers() throws SQLException {
        return false;
    }

    @Override
    public boolean storesUpperCaseQuotedIdentifiers() throws SQLException {
        return false;
    }

    @Override
    public boolean storesLowerCaseQuotedIdentifiers() throws SQLException {
        return false;
    }

    @Override
    public boolean storesMixedCaseQuotedIdentifiers() throws SQLException {
        return false;
    }

    @Override
    public String getSQLKeywords() throws SQLException {
        return "";
    }

    @Override
    public String getNumericFunctions() throws SQLException {
        return "";
    }

    @Override
    public String getStringFunctions() throws SQLException {
        return "";
    }

    @Override
    public String getSystemFunctions() throws SQLException {
        return "";
    }

    @Override
    public String getTimeDateFunctions() throws SQLException {
        return "";
    }

    @Override
    public String getSearchStringEscape() throws SQLException {
        return "";
    }

    @Override
    public String getExtraNameCharacters() throws SQLException {
        return "";
    }

    @Override
    public boolean supportsAlterTableWithAddColumn() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsAlterTableWithDropColumn() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsColumnAliasing() throws SQLException {
        return false;
    }

    @Override
    public boolean nullPlusNonNullIsNull() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsConvert() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsConvert(int fromType, int toType) throws SQLException {
        return false;
    }

    @Override
    public boolean supportsTableCorrelationNames() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsDifferentTableCorrelationNames() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsExpressionsInOrderBy() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsOrderByUnrelated() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsGroupBy() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsGroupByUnrelated() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsGroupByBeyondSelect() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsLikeEscapeClause() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsMultipleResultSets() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsMultipleTransactions() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsNonNullableColumns() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsMinimumSQLGrammar() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsCoreSQLGrammar() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsExtendedSQLGrammar() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsANSI92EntryLevelSQL() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsANSI92IntermediateSQL() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsANSI92FullSQL() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsIntegrityEnhancementFacility() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsOuterJoins() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsFullOuterJoins() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsLimitedOuterJoins() throws SQLException {
        return false;
    }

    @Override
    public String getSchemaTerm() throws SQLException {
        return "";
    }

    @Override
    public String getProcedureTerm() throws SQLException {
        return "";
    }

    @Override
    public String getCatalogTerm() throws SQLException {
        return "database";
    }

    @Override
    public boolean isCatalogAtStart() throws SQLException {
        return true;
    }

    @Override
    public String getCatalogSeparator() throws SQLException {
        return ".";
    }

    @Override
    public boolean supportsSchemasInDataManipulation() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsSchemasInProcedureCalls() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsSchemasInTableDefinitions() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsSchemasInIndexDefinitions() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsSchemasInPrivilegeDefinitions() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsCatalogsInDataManipulation() throws SQLException {
        return true;
    }

    @Override
    public boolean supportsCatalogsInProcedureCalls() throws SQLException {
        return true;
    }

    @Override
    public boolean supportsCatalogsInTableDefinitions() throws SQLException {
        return true;
    }

    @Override
    public boolean supportsCatalogsInIndexDefinitions() throws SQLException {
        return true;
    }

    @Override
    public boolean supportsCatalogsInPrivilegeDefinitions() throws SQLException {
        return true;
    }

    @Override
    public boolean supportsPositionedDelete() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsPositionedUpdate() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsSelectForUpdate() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsStoredProcedures() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsSubqueriesInComparisons() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsSubqueriesInExists() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsSubqueriesInIns() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsSubqueriesInQuantifieds() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsCorrelatedSubqueries() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsUnion() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsUnionAll() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsOpenCursorsAcrossCommit() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsOpenCursorsAcrossRollback() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsOpenStatementsAcrossCommit() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsOpenStatementsAcrossRollback() throws SQLException {
        return false;
    }

    @Override
    public int getMaxBinaryLiteralLength() throws SQLException {
        return 0;
    }

    @Override
    public int getMaxCharLiteralLength() throws SQLException {
        return 0;
    }

    @Override
    public int getMaxColumnNameLength() throws SQLException {
        return 0;
    }

    @Override
    public int getMaxColumnsInGroupBy() throws SQLException {
        return 0;
    }

    @Override
    public int getMaxColumnsInIndex() throws SQLException {
        return 0;
    }

    @Override
    public int getMaxColumnsInOrderBy() throws SQLException {
        return 0;
    }

    @Override
    public int getMaxColumnsInSelect() throws SQLException {
        return 0;
    }

    @Override
    public int getMaxColumnsInTable() throws SQLException {
        return 0;
    }

    @Override
    public int getMaxConnections() throws SQLException {
        return 0;
    }

    @Override
    public int getMaxCursorNameLength() throws SQLException {
        return 0;
    }

    @Override
    public int getMaxIndexLength() throws SQLException {
        return 0;
    }

    @Override
    public int getMaxSchemaNameLength() throws SQLException {
        return 0;
    }

    @Override
    public int getMaxProcedureNameLength() throws SQLException {
        return 0;
    }

    @Override
    public int getMaxCatalogNameLength() throws SQLException {
        return 0;
    }

    @Override
    public int getMaxRowSize() throws SQLException {
        return 0;
    }

    @Override
    public boolean doesMaxRowSizeIncludeBlobs() throws SQLException {
        return false;
    }

    @Override
    public int getMaxStatementLength() throws SQLException {
        return 0;
    }

    @Override
    public int getMaxStatements() throws SQLException {
        return 0;
    }

    @Override
    public int getMaxTableNameLength() throws SQLException {
        return 0;
    }

    @Override
    public int getMaxTablesInSelect() throws SQLException {
        return 0;
    }

    @Override
    public int getMaxUserNameLength() throws SQLException {
        return 0;
    }

    @Override
    public int getDefaultTransactionIsolation() throws SQLException {
        return 0;
    }

    @Override
    public boolean supportsTransactions() throws SQLException {
        return true;
    }

    @Override
    public boolean supportsTransactionIsolationLevel(int level) throws SQLException {
        return true;
    }

    @Override
    public boolean supportsDataDefinitionAndDataManipulationTransactions() throws SQLException {
        return true;
    }

    @Override
    public boolean supportsDataManipulationTransactionsOnly() throws SQLException {
        return true;
    }

    @Override
    public boolean dataDefinitionCausesTransactionCommit() throws SQLException {
        return true;
    }

    @Override
    public boolean dataDefinitionIgnoredInTransactions() throws SQLException {
        return true;
    }

    @Override
    public ResultSet getProcedures(String catalog, String schemaPattern, String procedureNamePattern) throws SQLException {
        return null;
    }

    @Override
    public ResultSet getProcedureColumns(String catalog, String schemaPattern, String procedureNamePattern, String columnNamePattern) throws SQLException {
        return null;
    }

    @Override
    public ResultSet getSchemas() throws SQLException {
        return new SsemWebResultSet(new ArrayList<>());
    }

    @Override
    public ResultSet getCatalogs() throws SQLException {
//        Log.d("getCatalogs called");
        List<Map<String, Object>> rows = new ArrayList<>();
        // DataGrip이 요청할 수 있도록 기본 schema 외에도 nve 등을 추가
        for (String s : admin.getSchemas()) {
            Map<String, Object> r = new java.util.LinkedHashMap<>();
            r.put("TABLE_CATALOG", s);
            rows.add(r);
        }
        return new SsemWebResultSet(rows);
    }

    @Override
    public ResultSet getTableTypes() throws SQLException {
//        Log.d("getTableTypes");
        List<Map<String, Object>> types = new ArrayList<>();
        types.add(Map.of("TABLE_TYPE", "TABLE"));
        types.add(Map.of("TABLE_TYPE", "SYSTEM TABLE"));
        types.add(Map.of("TABLE_TYPE", "SYSTEM VIEW"));
        types.add(Map.of("TABLE_TYPE", "VIEW"));
        types.add(Map.of("TABLE_TYPE", "LOCAL TEMPORARY"));
        return new SsemWebResultSet(types);
    }

    @Override
    public ResultSet getColumnPrivileges(String catalog, String schema, String table, String columnNamePattern) throws SQLException {
        return null;
    }

    @Override
    public ResultSet getTablePrivileges(String catalog, String schemaPattern, String tableNamePattern) throws SQLException {
//        Log.d("getTablePrivileges" + " : " + catalog + ", " + schemaPattern + ", " + tableNamePattern);
        return null;
    }

    @Override
    public ResultSet getBestRowIdentifier(String catalog, String schema, String table, int scope, boolean nullable) throws SQLException {
        return null;
    }

    @Override
    public ResultSet getVersionColumns(String catalog, String schema, String table) throws SQLException {
        return null;
    }

    @Override
    public ResultSet getPrimaryKeys(String catalog, String schema, String table) throws SQLException {
//        Log.d("getPrimaryKeys catalog: " + catalog + ", schema: " + schema + ", table: " + table);
        String currentSchema = admin.getSchemas().get(0);
        String query = "SELECT TABLE_NAME, COLUMN_NAME, ORDINAL_POSITION AS KEY_SEQ, CONSTRAINT_NAME AS PK_NAME " +
                       "FROM information_schema.KEY_COLUMN_USAGE " +
                       "WHERE CONSTRAINT_NAME = 'PRIMARY' AND TABLE_SCHEMA = DATABASE()";
        if (table != null && !table.isEmpty()) {
            query += " AND TABLE_NAME = '" + table + "'";
        }
        query += " ORDER BY COLUMN_NAME";
        List<Map<String, Object>> rawRows = admin.getMetaData(currentSchema, query);
        List<Map<String, Object>> jdbcRows = new ArrayList<>();
        for (Map<String, Object> row : rawRows) {
            Map<String, Object> r = new java.util.LinkedHashMap<>();
            r.put("TABLE_CAT", catalog);
            r.put("TABLE_SCHEM", currentSchema);
            r.put("TABLE_NAME", getString(row, "TABLE_NAME", "table_name", ""));
            r.put("COLUMN_NAME", getString(row, "COLUMN_NAME", "column_name", ""));
            r.put("KEY_SEQ", Integer.parseInt(getString(row, "KEY_SEQ", "key_seq", "1")));
            r.put("PK_NAME", getString(row, "PK_NAME", "pk_name", "PRIMARY"));
            jdbcRows.add(r);
        }
        return new SsemWebResultSet(jdbcRows);
    }

    @Override
    public ResultSet getImportedKeys(String catalog, String schema, String table) throws SQLException {
//        Log.d("getImportedKeys catalog: " + catalog + ", schema: " + schema + ", table: " + table);
        String currentCatalog = (catalog != null && !catalog.isEmpty()) ? catalog : connection.getCatalog();
        String query = "SELECT REFERENCED_TABLE_NAME AS PKTABLE_NAME, REFERENCED_COLUMN_NAME AS PKCOLUMN_NAME, " +
                       "TABLE_NAME AS FKTABLE_NAME, COLUMN_NAME AS FKCOLUMN_NAME, " +
                       "ORDINAL_POSITION AS KEY_SEQ, CONSTRAINT_NAME AS FK_NAME " +
                       "FROM information_schema.KEY_COLUMN_USAGE " +
                       "WHERE TABLE_SCHEMA = DATABASE() AND REFERENCED_TABLE_NAME IS NOT NULL";
        if (table != null && !table.isEmpty()) {
            query += " AND TABLE_NAME = '" + table + "'";
        }
        query += " ORDER BY PKTABLE_NAME, KEY_SEQ";
        List<Map<String, Object>> rawRows = admin.getMetaData(currentCatalog, query);
        List<Map<String, Object>> jdbcRows = new ArrayList<>();
        for (Map<String, Object> row : rawRows) {
            Map<String, Object> r = new java.util.LinkedHashMap<>();
            r.put("PKTABLE_CAT", currentCatalog);
            r.put("PKTABLE_SCHEM", null);
            r.put("PKTABLE_NAME", getString(row, "PKTABLE_NAME", "pktable_name", ""));
            r.put("PKCOLUMN_NAME", getString(row, "PKCOLUMN_NAME", "pkcolumn_name", ""));
            r.put("FKTABLE_CAT", currentCatalog);
            r.put("FKTABLE_SCHEM", null);
            r.put("FKTABLE_NAME", getString(row, "FKTABLE_NAME", "fktable_name", ""));
            r.put("FKCOLUMN_NAME", getString(row, "FKCOLUMN_NAME", "fkcolumn_name", ""));
            r.put("KEY_SEQ", Integer.parseInt(getString(row, "KEY_SEQ", "key_seq", "1")));
            r.put("UPDATE_RULE", DatabaseMetaData.importedKeyNoAction);
            r.put("DELETE_RULE", DatabaseMetaData.importedKeyNoAction);
            r.put("FK_NAME", getString(row, "FK_NAME", "fk_name", ""));
            r.put("PK_NAME", "PRIMARY");
            r.put("DEFERRABILITY", DatabaseMetaData.importedKeyNotDeferrable);
            jdbcRows.add(r);
        }
        return new SsemWebResultSet(jdbcRows);
    }

    @Override
    public ResultSet getExportedKeys(String catalog, String schema, String table) throws SQLException {
        return new SsemWebResultSet(new ArrayList<>());
    }

    @Override
    public ResultSet getCrossReference(String parentCatalog, String parentSchema, String parentTable, String foreignCatalog, String foreignSchema, String foreignTable) throws SQLException {
        return new SsemWebResultSet(new ArrayList<>());
    }

    @Override
    public ResultSet getTypeInfo() throws SQLException {
        return new SsemWebResultSet(new ArrayList<>());
    }

    @Override
    public ResultSet getIndexInfo(String catalog, String schema, String table, boolean unique, boolean approximate) throws SQLException {
        isInit = true;
//        Log.d("getIndexInfo catalog: " + catalog + ", schema: " + schema + ", table: " + table + ", unique: " + unique);
        String currentCatalog = (catalog != null && !catalog.isEmpty()) ? catalog : connection.getCatalog();
        String query = "SELECT TABLE_NAME, NON_UNIQUE, INDEX_NAME, SEQ_IN_INDEX AS ORDINAL_POSITION, " +
                       "COLUMN_NAME, COLLATION AS ASC_OR_DESC, CARDINALITY, INDEX_TYPE " +
                       "FROM information_schema.STATISTICS " +
                       "WHERE TABLE_SCHEMA = DATABASE()";
        if (table != null && !table.isEmpty()) {
            query += " AND TABLE_NAME = '" + table + "'";
        }
        if (unique) {
            query += " AND NON_UNIQUE = 0";
        }
        query += " ORDER BY NON_UNIQUE, INDEX_NAME, SEQ_IN_INDEX";
        List<Map<String, Object>> rawRows = admin.getMetaData(currentCatalog, query);
        List<Map<String, Object>> jdbcRows = new ArrayList<>();
        for (Map<String, Object> row : rawRows) {
            Map<String, Object> r = new java.util.LinkedHashMap<>();
            r.put("TABLE_CAT", currentCatalog);
            r.put("TABLE_SCHEM", null);
            r.put("TABLE_NAME", getString(row, "TABLE_NAME", "table_name", ""));
            
            Object nonUniqueObj = row.get("NON_UNIQUE") != null ? row.get("NON_UNIQUE") : row.get("non_unique");
            boolean nonUnique = nonUniqueObj != null && !String.valueOf(nonUniqueObj).equals("0");
            r.put("NON_UNIQUE", nonUnique);
            
            r.put("INDEX_QUALIFIER", "");
            r.put("INDEX_NAME", getString(row, "INDEX_NAME", "index_name", ""));
            r.put("TYPE", DatabaseMetaData.tableIndexOther);
            r.put("ORDINAL_POSITION", Integer.parseInt(getString(row, "ORDINAL_POSITION", "ordinal_position", "1")));
            r.put("COLUMN_NAME", getString(row, "COLUMN_NAME", "column_name", ""));
            r.put("ASC_OR_DESC", getString(row, "ASC_OR_DESC", "asc_or_desc", "A"));
            r.put("CARDINALITY", 0);
            r.put("PAGES", 0);
            r.put("FILTER_CONDITION", null);
            jdbcRows.add(r);
        }
        return new SsemWebResultSet(jdbcRows);
    }

    @Override
    public boolean supportsResultSetType(int type) throws SQLException {
        return false;
    }

    @Override
    public boolean supportsResultSetConcurrency(int type, int concurrency) throws SQLException {
        return false;
    }

    @Override
    public boolean ownUpdatesAreVisible(int type) throws SQLException {
        return false;
    }

    @Override
    public boolean ownDeletesAreVisible(int type) throws SQLException {
        return false;
    }

    @Override
    public boolean ownInsertsAreVisible(int type) throws SQLException {
        return false;
    }

    @Override
    public boolean othersUpdatesAreVisible(int type) throws SQLException {
        return false;
    }

    @Override
    public boolean othersDeletesAreVisible(int type) throws SQLException {
        return false;
    }

    @Override
    public boolean othersInsertsAreVisible(int type) throws SQLException {
        return false;
    }

    @Override
    public boolean updatesAreDetected(int type) throws SQLException {
        return false;
    }

    @Override
    public boolean deletesAreDetected(int type) throws SQLException {
        return false;
    }

    @Override
    public boolean insertsAreDetected(int type) throws SQLException {
        return false;
    }

    @Override
    public boolean supportsBatchUpdates() throws SQLException {
        return false;
    }

    @Override
    public ResultSet getUDTs(String catalog, String schemaPattern, String typeNamePattern, int[] types) throws SQLException {
        return null;
    }

    @Override
    public Connection getConnection() throws SQLException {
        return null;
    }

    @Override
    public boolean supportsSavepoints() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsNamedParameters() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsMultipleOpenResults() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsGetGeneratedKeys() throws SQLException {
        return false;
    }

    @Override
    public ResultSet getSuperTypes(String catalog, String schemaPattern, String typeNamePattern) throws SQLException {
        return null;
    }

    @Override
    public ResultSet getSuperTables(String catalog, String schemaPattern, String tableNamePattern) throws SQLException {
        return null;
    }

    @Override
    public ResultSet getAttributes(String catalog, String schemaPattern, String typeNamePattern, String attributeNamePattern) throws SQLException {
        return null;
    }

    @Override
    public boolean supportsResultSetHoldability(int holdability) throws SQLException {
        return false;
    }

    @Override
    public int getResultSetHoldability() throws SQLException {
        return 0;
    }

    @Override
    public int getDatabaseMajorVersion() throws SQLException {
        return 0;
    }

    @Override
    public int getDatabaseMinorVersion() throws SQLException {
        return 0;
    }

    @Override
    public int getJDBCMajorVersion() throws SQLException {
        return 0;
    }

    @Override
    public int getJDBCMinorVersion() throws SQLException {
        return 0;
    }

    @Override
    public int getSQLStateType() throws SQLException {
        return 0;
    }

    @Override
    public boolean locatorsUpdateCopy() throws SQLException {
        return false;
    }

    @Override
    public boolean supportsStatementPooling() throws SQLException {
        return false;
    }

    @Override
    public RowIdLifetime getRowIdLifetime() throws SQLException {
        return null;
    }

    @Override
    public ResultSet getSchemas(String catalog, String schemaPattern) throws SQLException {
//        Log.d("getSchema " + "catalog: " + catalog + ", schemaPattern: " + schemaPattern);
        return new SsemWebResultSet(new ArrayList<>());
    }

    @Override
    public boolean supportsStoredFunctionsUsingCallSyntax() throws SQLException {
        return false;
    }

    @Override
    public boolean autoCommitFailureClosesAllResultSets() throws SQLException {
        return false;
    }

    @Override
    public ResultSet getClientInfoProperties() throws SQLException {
        return null;
    }

    @Override
    public ResultSet getFunctions(String catalog, String schemaPattern, String functionNamePattern) throws SQLException {
        return null;
    }

    @Override
    public ResultSet getFunctionColumns(String catalog, String schemaPattern, String functionNamePattern, String columnNamePattern) throws SQLException {
        return null;
    }

    @Override
    public ResultSet getPseudoColumns(String catalog, String schemaPattern, String tableNamePattern, String columnNamePattern) throws SQLException {
        return null;
    }

    @Override
    public boolean generatedKeyAlwaysReturned() throws SQLException {
        return false;
    }

    @Override
    public <T> T unwrap(Class<T> iface) throws SQLException {
        return null;
    }

    @Override
    public boolean isWrapperFor(Class<?> iface) throws SQLException {
        return false;
    }

    private String getString(Map<String, Object> row, String key1, String key2, String defaultVal) {
        Object v = row.get(key1);
        if (v == null) v = row.get(key2);
        return v != null ? String.valueOf(v) : defaultVal;
    }

    private int sqlTypeToInt(String typeName) {
        if (typeName == null) return java.sql.Types.VARCHAR;
        String t = typeName.toLowerCase();
        if (t.contains("bigint")) return java.sql.Types.BIGINT;
        if (t.contains("tinyint") || t.contains("smallint")) return java.sql.Types.SMALLINT;
        if (t.contains("int")) return java.sql.Types.INTEGER;
        if (t.contains("float")) return java.sql.Types.FLOAT;
        if (t.contains("double")) return java.sql.Types.DOUBLE;
        if (t.contains("decimal") || t.contains("numeric")) return java.sql.Types.DECIMAL;
        if (t.contains("bool") || t.equals("bit")) return java.sql.Types.BOOLEAN;
        if (t.contains("datetime") || t.contains("timestamp")) return java.sql.Types.TIMESTAMP;
        if (t.contains("date")) return java.sql.Types.DATE;
        if (t.contains("time")) return java.sql.Types.TIME;
        if (t.contains("blob") || t.contains("binary")) return java.sql.Types.BLOB;
        if (t.contains("text")) return java.sql.Types.CLOB;
        return java.sql.Types.VARCHAR;
    }
}
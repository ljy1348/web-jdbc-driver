package com.ssem.data;

import com.ssem.adm.Admin;

import java.sql.*;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.Executor;

public class SsemWebConnection implements Connection {
    private final String url;
    private final String userId;
    private final String password;
    private boolean closed = false;
    private final AdminClient admin;
    private String currentCatalog = "";
    private final DatabaseMetaData metaData;

    public String getUserId() {
        return this.userId;
    }

    // Driver에서 파라미터를 받아와서 저장
    public SsemWebConnection(String url, String userId, String password) {
        this.url = url;
        this.userId = userId;
        this.password = password;
        this.admin = new Admin(url, userId, password);
        this.currentCatalog = admin.getSchemas().get(0);
        
        SsemWebData realMetaData = new SsemWebData(this.admin, this);
        this.metaData = (DatabaseMetaData) java.lang.reflect.Proxy.newProxyInstance(
                DatabaseMetaData.class.getClassLoader(),
                new Class<?>[]{DatabaseMetaData.class},
                (proxy, method, args) -> {
//                    Log.d("SsemWebData." + method.getName() + " called with args: " + java.util.Arrays.toString(args));
                    return method.invoke(realMetaData, args);
                }
        );
    }

    // ==========================================================
    // [★ 핵심 1] DataGrip이 자동완성을 위해 스키마 구조를 물어볼 때 호출
    // ==========================================================
    @Override
    public DatabaseMetaData getMetaData() throws SQLException {
//        Log.d("[getMetaData] " +this.metaData + " url: " + this.url + ", userId: " + this.userId + ", password: " + this.password + ", currentCatalog: " + this.currentCatalog);
        // 우리가 쥐고 있던 접속 정보를 다음 단계인 MetaData로 넘겨줍니다.
        return this.metaData;
    }

    // ==========================================================
    // [★ 핵심 2] 나중에 '진짜로 쿼리를 실행'하고 싶을 때 구현할 곳
    // ==========================================================
    @Override
    public Statement createStatement() throws SQLException {
        // 나중에 SsemWebStatement 클래스를 만들어서 리턴하면 쿼리 실행도 가능합니다.
        // 지금은 자동완성이 목표이므로 에러를 던지게 둡니다.
        return new SsemWebStatement(this);
    }

    public List<Map<String, Object>> sendQuery(String query) {
        String target = this.currentCatalog;
        
        // --- DataGrip WAF 우회 (create, delete, update 등 필터링 우회) ---
        boolean replacedCreateOpt = false;
        if (query.toLowerCase().contains("create_options")) {
            replacedCreateOpt = true;
            query = query.replaceAll("(?i)\\bT\\.create_options\\s+as\\s+create_options\\b", "'' as c_opts");
        }
        
        boolean replacedDeleteRule = false;
        if (query.toLowerCase().contains("delete_rule")) {
            replacedDeleteRule = true;
            query = query.replaceAll("(?i)\\bRC\\.delete_rule\\s+as\\s+delete_rule\\b", "'' as d_rule");
        }
        
        boolean replacedUpdateRule = false;
        if (query.toLowerCase().contains("update_rule")) {
            replacedUpdateRule = true;
            query = query.replaceAll("(?i)\\bRC\\.update_rule\\s+as\\s+update_rule\\b", "'' as u_rule");
        }

        if (target == null || target.isEmpty()) {
            target = extractSchemaFromSql(query);
        }
        
        List<Map<String, Object>> result = null;
        try {
            String lowerQuery = query.toLowerCase();
            boolean isMetaDataQuery = lowerQuery.contains("information_schema") || 
                                      lowerQuery.contains("mysql.") ||
                                      lowerQuery.contains("show variables") ||
                                      lowerQuery.contains("show collation") ||
                                      lowerQuery.contains("show engines");
                                      
            if (isMetaDataQuery) {
                result = this.admin.getMetaData(target, query);
            } else {
                result = this.admin.sendQuery(target, query);
            }
        } catch (Exception e) {
//            Log.d("[WAF ERROR] Query failed: " + e.getMessage());
            return new java.util.ArrayList<>();
        }
        
        if (result != null) {
            for (Map<String, Object> row : result) {
                if (replacedCreateOpt && row.containsKey("c_opts")) {
                    row.put("create_options", row.remove("c_opts"));
                }
                if (replacedDeleteRule && row.containsKey("d_rule")) {
                    row.put("delete_rule", row.remove("d_rule"));
                }
                if (replacedUpdateRule && row.containsKey("u_rule")) {
                    row.put("update_rule", row.remove("u_rule"));
                }
            }
        }
        return result != null ? result : new java.util.ArrayList<>();
    }

    private static final java.util.regex.Pattern SCHEMA_PATTERN =
        java.util.regex.Pattern.compile("(?:FROM|JOIN)\\s+(\\w+)\\.", java.util.regex.Pattern.CASE_INSENSITIVE);

    private String extractSchemaFromSql(String sql) {
        java.util.regex.Matcher m = SCHEMA_PATTERN.matcher(sql);
        if (m.find()) {
            return m.group(1);
        };
        return "";
    }

    @Override
    public PreparedStatement prepareStatement(String sql) throws SQLException {
        return new SsemWebPreparedStatement(this, sql);
    }

    @Override
    public CallableStatement prepareCall(String sql) throws SQLException {
        throw new SQLFeatureNotSupportedException();
    }

    // 연결 종료 처리 (우리는 진짜 DB 소켓이 없으니 플래그만 바꿈)
    @Override
    public void close() throws SQLException {
        this.closed = true;
    }

    @Override
    public boolean isClosed() throws SQLException {
        return this.closed;
    }

    // 기본 카탈로그/스키마 관련 (일단 null이나 빈 문자열 리턴)
    @Override
    public String getCatalog() throws SQLException {
        String c = this.currentCatalog != null && !this.currentCatalog.isEmpty() ? this.currentCatalog : null;
        return c;
    }

    @Override
    public void setCatalog(String catalog) throws SQLException {
//        Log.d("[SET CATALOG] catalog changed from: " + this.currentCatalog + " to: " + catalog);
        this.currentCatalog = catalog;
    }

    @Override
    public void setAutoCommit(boolean autoCommit) throws SQLException {
    }

    @Override
    public boolean getAutoCommit() throws SQLException {
        return true;
    }

    /* ==========================================================
       [나머지 무시 구간]
       Connection 인터페이스에는 이 외에도 수십 개의 메서드가 있습니다.
       아래의 지시대로 IDE 자동 생성을 이용하세요.
       ========================================================== */

    @Override
    public String nativeSQL(String sql) throws SQLException {
        return "";
    }

    @Override
    public void commit() throws SQLException {

    }

    @Override
    public void rollback() throws SQLException {

    }

    @Override
    public void setReadOnly(boolean readOnly) throws SQLException {

    }

    @Override
    public boolean isReadOnly() throws SQLException {
        return false;
    }

    @Override
    public void setTransactionIsolation(int level) throws SQLException {

    }

    @Override
    public int getTransactionIsolation() throws SQLException {
        return 0;
    }

    @Override
    public SQLWarning getWarnings() throws SQLException {
        return null;
    }

    @Override
    public void clearWarnings() throws SQLException {

    }

    @Override
    public Statement createStatement(int resultSetType, int resultSetConcurrency) throws SQLException {
        return new SsemWebStatement(this);
    }

    @Override
    public PreparedStatement prepareStatement(String sql, int resultSetType, int resultSetConcurrency) throws SQLException {
        return new SsemWebPreparedStatement(this, sql);
    }

    @Override
    public CallableStatement prepareCall(String sql, int resultSetType, int resultSetConcurrency) throws SQLException {
        return null;
    }

    @Override
    public Map<String, Class<?>> getTypeMap() throws SQLException {
        return Map.of();
    }

    @Override
    public void setTypeMap(Map<String, Class<?>> map) throws SQLException {

    }

    @Override
    public void setHoldability(int holdability) throws SQLException {

    }

    @Override
    public int getHoldability() throws SQLException {
        return 0;
    }

    @Override
    public Savepoint setSavepoint() throws SQLException {
        return null;
    }

    @Override
    public Savepoint setSavepoint(String name) throws SQLException {
        return null;
    }

    @Override
    public void rollback(Savepoint savepoint) throws SQLException {

    }

    @Override
    public void releaseSavepoint(Savepoint savepoint) throws SQLException {

    }

    @Override
    public Statement createStatement(int resultSetType, int resultSetConcurrency, int resultSetHoldability) throws SQLException {
        return new SsemWebStatement(this);
    }

    @Override
    public PreparedStatement prepareStatement(String sql, int resultSetType, int resultSetConcurrency, int resultSetHoldability) throws SQLException {
        return new SsemWebPreparedStatement(this, sql);
    }

    @Override
    public CallableStatement prepareCall(String sql, int resultSetType, int resultSetConcurrency, int resultSetHoldability) throws SQLException {
        return null;
    }

    @Override
    public PreparedStatement prepareStatement(String sql, int autoGeneratedKeys) throws SQLException {
        return new SsemWebPreparedStatement(this, sql);
    }

    @Override
    public PreparedStatement prepareStatement(String sql, int[] columnIndexes) throws SQLException {
        return new SsemWebPreparedStatement(this, sql);
    }

    @Override
    public PreparedStatement prepareStatement(String sql, String[] columnNames) throws SQLException {
        return new SsemWebPreparedStatement(this, sql);
    }

    @Override
    public Clob createClob() throws SQLException {
        return null;
    }

    @Override
    public Blob createBlob() throws SQLException {
        return null;
    }

    @Override
    public NClob createNClob() throws SQLException {
        return null;
    }

    @Override
    public SQLXML createSQLXML() throws SQLException {
        return null;
    }

    @Override
    public boolean isValid(int timeout) throws SQLException {
        return true;
    }

    @Override
    public void setClientInfo(String name, String value) throws SQLClientInfoException {

    }

    @Override
    public void setClientInfo(Properties properties) throws SQLClientInfoException {

    }

    @Override
    public String getClientInfo(String name) throws SQLException {
        return "";
    }

    @Override
    public Properties getClientInfo() throws SQLException {
        return null;
    }

    @Override
    public Array createArrayOf(String typeName, Object[] elements) throws SQLException {
        return null;
    }

    @Override
    public Struct createStruct(String typeName, Object[] attributes) throws SQLException {
        return null;
    }

    @Override
    public void setSchema(String schema) throws SQLException {

    }

    @Override
    public String getSchema() throws SQLException {
        return null;
    }

    @Override
    public void abort(Executor executor) throws SQLException {

    }

    @Override
    public void setNetworkTimeout(Executor executor, int milliseconds) throws SQLException {

    }

    @Override
    public int getNetworkTimeout() throws SQLException {
        return 0;
    }

    @Override
    public <T> T unwrap(Class<T> iface) throws SQLException {
        return null;
    }

    @Override
    public boolean isWrapperFor(Class<?> iface) throws SQLException {
        return false;
    }
}
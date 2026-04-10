package com.ssem.data;

import com.ssem.adm.Admin;

import java.sql.*;
import java.util.List;
import java.util.Map;

public class SsemWebStatement implements Statement {

    private final SsemWebConnection connection;
    private ResultSet currentResultSet;
    private int updateCount = -1;
    private boolean closed = false;
    private int fetchSize = 0;
    private int maxRows = 0;

    public SsemWebStatement(SsemWebConnection connection) {
        this.connection = connection;
    }

    @Override
    public ResultSet executeQuery(String sql) throws SQLException {
//        Log.d("[stmt] executeQuery: " + sql);
        checkClosed();

        String cleanSql = sql.replaceAll("(?s)/\\*.*?\\*/", "").replaceAll("(?m)^\\s*--.*$", "").trim();
        String lowerSql = cleanSql.toLowerCase();

        // USE 구문 처리 (서버로 안 보내고 자체 카탈로그 변경)
        if (lowerSql.startsWith("use ")) {
            String newCatalog = cleanSql.substring(4).replace("`", "").replace("'", "").replace("\"", "").trim();
            if (newCatalog.endsWith(";")) newCatalog = newCatalog.substring(0, newCatalog.length() - 1).trim();
            connection.setCatalog(newCatalog);
            
            // 빈 결과를 리턴
            List<Map<String, Object>> rows = new java.util.ArrayList<>();
            this.currentResultSet = new SsemWebResultSet(rows);
            this.updateCount = -1;
            return this.currentResultSet;
        }

        // DataGrip이 현재 카탈로그(데이터베이스)를 확인할 때 빈 값을 반환하면 연결이 풀린 것으로 간주하므로, 제대로 매핑해 줍니다.
        if (lowerSql.contains("select database()") || lowerSql.contains("select schema()")) {
            List<Map<String, Object>> rows = new java.util.ArrayList<>();
            Map<String, Object> r = new java.util.LinkedHashMap<>();
            r.put("database()", connection.getCatalog());
            r.put("schema()", connection.getCatalog());
            r.put("left(user(),instr(concat(user(),'@'),'@')-1)", connection.getUserId() != null ? connection.getUserId() : "root");
            r.put("1003", 1003);
            r.put("1007", 1007);
            rows.add(r);
            this.currentResultSet = new SsemWebResultSet(rows);
            return this.currentResultSet;
        }

        this.currentResultSet = new SsemWebResultSet(this.connection.sendQuery(sql));
        this.updateCount = -1;
        return this.currentResultSet;
    }

    @Override
    public int executeUpdate(String sql) throws SQLException {
//        Log.d("[stmt] executeUpdate: " + sql);
        checkClosed();
        
        // 서버로 DML 쿼리를 전송하여 실행
        List<Map<String, Object>> result = this.connection.sendQuery(sql);
        this.currentResultSet = null;
        
        // 결과가 비어있지 않고 숫자값을 반환한다면 해당 값을 사용, 기본적으로는 1 반환
        this.updateCount = 1;
        if (result != null && !result.isEmpty() && result.get(0).values().iterator().hasNext()) {
            Object firstVal = result.get(0).values().iterator().next();
            if (firstVal instanceof Number) {
                this.updateCount = ((Number) firstVal).intValue();
            }
        }
        
        return this.updateCount;
    }

    @Override
    public boolean execute(String sql) throws SQLException {
//        Log.d("[stmt] execute: " + sql);
        checkClosed();
        
        String cleanSql = sql.replaceAll("(?s)/\\*.*?\\*/", "").replaceAll("(?m)^\\s*--.*$", "").trim();
        String upperSql = cleanSql.toUpperCase();
        
        // USE 구문 처리
        if (upperSql.startsWith("USE ")) {
            String newCatalog = cleanSql.substring(4).replace("`", "").replace("'", "").replace("\"", "").trim();
            if (newCatalog.endsWith(";")) newCatalog = newCatalog.substring(0, newCatalog.length() - 1).trim();
            connection.setCatalog(newCatalog);
            
            this.currentResultSet = new SsemWebResultSet(new java.util.ArrayList<>());
            this.updateCount = -1;
            return true; // 스키마 변경 시에도 빈 결과를 리턴했다고 알려줌
        }
        
        if (upperSql.startsWith("INSERT") || upperSql.startsWith("UPDATE") || upperSql.startsWith("DELETE") || upperSql.startsWith("SET ")) {
            executeUpdate(sql);
            return false;
        } else {
            executeQuery(sql);
            return true;
        }
    }

    @Override
    public ResultSet getResultSet() throws SQLException {
//        Log.d("[stmt] getResultSet");
        checkClosed();
        return this.currentResultSet;
    }

    @Override
    public int getUpdateCount() throws SQLException {
        checkClosed();
        return this.updateCount;
    }

    @Override
    public boolean getMoreResults() throws SQLException {
        checkClosed();
        // 다중 ResultSet을 지원하지 않는 경우 보통 false를 반환하고
        // 현재 ResultSet을 닫고 updateCount를 -1로 설정합니다.
        if (this.currentResultSet != null) {
            this.currentResultSet.close();
            this.currentResultSet = null;
        }
        this.updateCount = -1;
        return false;
    }

    @Override
    public void close() throws SQLException {
        if (!this.closed) {
            if (this.currentResultSet != null) {
                this.currentResultSet.close();
            }
            this.closed = true;
        }
    }

    @Override
    public boolean isClosed() throws SQLException {
        return this.closed;
    }

    private void checkClosed() throws SQLException {
        if (this.closed) {
            throw new SQLException("Statement is already closed.");
        }
    }

    @Override
    public void setFetchSize(int rows) throws SQLException {
        checkClosed();
        this.fetchSize = rows;
    }

    @Override
    public int getFetchSize() throws SQLException {
        checkClosed();
        return this.fetchSize;
    }

    @Override
    public int getMaxRows() throws SQLException {
        checkClosed();
        return this.maxRows;
    }

    @Override
    public void setMaxRows(int max) throws SQLException {
        checkClosed();
        this.maxRows = max;
    }

    // =========================================================================
    // 아래는 당장 필요하지 않거나 지원하지 않는 기능들 (기본값 반환 또는 예외 발생)
    // =========================================================================

    @Override
    public void setEscapeProcessing(boolean enable) throws SQLException { }

    @Override
    public int getQueryTimeout() throws SQLException { return 0; }

    @Override
    public void setQueryTimeout(int seconds) throws SQLException { }

    @Override
    public void cancel() throws SQLException {
        throw new SQLFeatureNotSupportedException("cancel not supported");
    }

    @Override
    public SQLWarning getWarnings() throws SQLException { return null; }

    @Override
    public void clearWarnings() throws SQLException { }

    @Override
    public void setCursorName(String name) throws SQLException {
        throw new SQLFeatureNotSupportedException("setCursorName not supported");
    }

    @Override
    public void setMaxFieldSize(int max) throws SQLException { }

    @Override
    public int getMaxFieldSize() throws SQLException { return 0; }

    @Override
    public void setFetchDirection(int direction) throws SQLException { }

    @Override
    public int getFetchDirection() throws SQLException {
        return ResultSet.FETCH_FORWARD;
    }

    @Override
    public int getResultSetConcurrency() throws SQLException {
        return ResultSet.CONCUR_READ_ONLY;
    }

    @Override
    public int getResultSetType() throws SQLException {
        return ResultSet.TYPE_FORWARD_ONLY;
    }

    @Override
    public void addBatch(String sql) throws SQLException {
        throw new SQLFeatureNotSupportedException("addBatch not supported");
    }

    @Override
    public void clearBatch() throws SQLException {
        throw new SQLFeatureNotSupportedException("clearBatch not supported");
    }

    @Override
    public int[] executeBatch() throws SQLException {
        throw new SQLFeatureNotSupportedException("executeBatch not supported");
    }

    @Override
    public Connection getConnection() throws SQLException {
        return this.connection;
    }

    @Override
    public boolean getMoreResults(int current) throws SQLException {
        return getMoreResults();
    }

    @Override
    public ResultSet getGeneratedKeys() throws SQLException {
        throw new SQLFeatureNotSupportedException("getGeneratedKeys not supported");
    }

    @Override
    public int executeUpdate(String sql, int autoGeneratedKeys) throws SQLException {
        throw new SQLFeatureNotSupportedException("executeUpdate with autoGeneratedKeys not supported");
    }

    @Override
    public int executeUpdate(String sql, int[] columnIndexes) throws SQLException {
        throw new SQLFeatureNotSupportedException("executeUpdate with columnIndexes not supported");
    }

    @Override
    public int executeUpdate(String sql, String[] columnNames) throws SQLException {
        throw new SQLFeatureNotSupportedException("executeUpdate with columnNames not supported");
    }

    @Override
    public boolean execute(String sql, int autoGeneratedKeys) throws SQLException {
        throw new SQLFeatureNotSupportedException("execute with autoGeneratedKeys not supported");
    }

    @Override
    public boolean execute(String sql, int[] columnIndexes) throws SQLException {
        throw new SQLFeatureNotSupportedException("execute with columnIndexes not supported");
    }

    @Override
    public boolean execute(String sql, String[] columnNames) throws SQLException {
        throw new SQLFeatureNotSupportedException("execute with columnNames not supported");
    }

    @Override
    public int getResultSetHoldability() throws SQLException {
        return ResultSet.CLOSE_CURSORS_AT_COMMIT;
    }

    @Override
    public boolean isPoolable() throws SQLException {
        return false;
    }

    @Override
    public void setPoolable(boolean poolable) throws SQLException { }

    @Override
    public void closeOnCompletion() throws SQLException { }

    @Override
    public boolean isCloseOnCompletion() throws SQLException {
        return false;
    }

    @Override
    public <T> T unwrap(Class<T> iface) throws SQLException {
        if (iface.isInstance(this)) {
            return iface.cast(this);
        }
        throw new SQLException("Cannot unwrap to " + iface.getName());
    }

    @Override
    public boolean isWrapperFor(Class<?> iface) throws SQLException {
        return iface.isInstance(this);
    }
}
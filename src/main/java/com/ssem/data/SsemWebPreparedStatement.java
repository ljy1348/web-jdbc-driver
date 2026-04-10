package com.ssem.data;

import java.io.InputStream;
import java.io.Reader;
import java.math.BigDecimal;
import java.net.URL;
import java.sql.*;
import java.util.Calendar;

public class SsemWebPreparedStatement extends SsemWebStatement implements PreparedStatement {

    private final String sql;
    private final java.util.Map<Integer, String> params = new java.util.HashMap<>();

    public SsemWebPreparedStatement(SsemWebConnection connection, String sql) {
        super(connection);
        this.sql = sql;
    }

    private String getBoundSql() {
        if (params.isEmpty() && !sql.contains("?")) return sql;
        StringBuilder sb = new StringBuilder();
        int paramIndex = 1;
        boolean inString = false;
        for (int i = 0; i < sql.length(); i++) {
            char c = sql.charAt(i);
            if (c == '\'') {
                inString = !inString;
                sb.append(c);
            } else if (c == '?' && !inString) {
                sb.append(params.getOrDefault(paramIndex, "NULL"));
                paramIndex++;
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    @Override
    public ResultSet executeQuery() throws SQLException {
        String bound = getBoundSql();
//        Log.d("[pstsm] executeQuery: " + bound);
        return executeQuery(bound);
    }

    @Override
    public int executeUpdate() throws SQLException {
        String bound = getBoundSql();
//        Log.d("[pstsm] executeUpdate: " + bound);
        return executeUpdate(bound);
    }

    @Override
    public boolean execute() throws SQLException {
        String bound = getBoundSql();
//        Log.d("[pstsm] execute: " + bound);
        return execute(bound);
    }

    private void setParam(int i, Object x) {
        if (x == null) {
            params.put(i, "NULL");
        } else if (x instanceof String) {
            params.put(i, "'" + ((String) x).replace("'", "''") + "'");
        } else if (x instanceof java.util.Date || x instanceof java.sql.Date || x instanceof Timestamp || x instanceof Time) {
            params.put(i, "'" + x.toString() + "'");
        } else {
            params.put(i, x.toString());
        }
    }

    @Override public void setNull(int i, int sqlType) throws SQLException { setParam(i, null); }
    @Override public void setBoolean(int i, boolean x) throws SQLException { setParam(i, x); }
    @Override public void setByte(int i, byte x) throws SQLException { setParam(i, x); }
    @Override public void setShort(int i, short x) throws SQLException { setParam(i, x); }
    @Override public void setInt(int i, int x) throws SQLException { setParam(i, x); }
    @Override public void setLong(int i, long x) throws SQLException { setParam(i, x); }
    @Override public void setFloat(int i, float x) throws SQLException { setParam(i, x); }
    @Override public void setDouble(int i, double x) throws SQLException { setParam(i, x); }
    @Override public void setBigDecimal(int i, BigDecimal x) throws SQLException { setParam(i, x); }
    @Override public void setString(int i, String x) throws SQLException { setParam(i, x); }
    @Override public void setBytes(int i, byte[] x) throws SQLException { setParam(i, "NULL"); }
    @Override public void setDate(int i, Date x) throws SQLException { setParam(i, x); }
    @Override public void setTime(int i, Time x) throws SQLException { setParam(i, x); }
    @Override public void setTimestamp(int i, Timestamp x) throws SQLException { setParam(i, x); }
    @Override public void setAsciiStream(int i, InputStream x, int length) throws SQLException {}
    @Override public void setUnicodeStream(int i, InputStream x, int length) throws SQLException {}
    @Override public void setBinaryStream(int i, InputStream x, int length) throws SQLException {}
    @Override public void clearParameters() throws SQLException { params.clear(); }
    @Override public void setObject(int i, Object x, int targetSqlType) throws SQLException { setParam(i, x); }
    @Override public void setObject(int i, Object x) throws SQLException { setParam(i, x); }
    @Override public void addBatch() throws SQLException {}
    @Override public void setCharacterStream(int i, Reader reader, int length) throws SQLException {}
    @Override public void setRef(int i, Ref x) throws SQLException {}
    @Override public void setBlob(int i, Blob x) throws SQLException {}
    @Override public void setClob(int i, Clob x) throws SQLException {}
    @Override public void setArray(int i, Array x) throws SQLException {}
    @Override public void setDate(int i, Date x, Calendar cal) throws SQLException { setParam(i, x); }
    @Override public void setTime(int i, Time x, Calendar cal) throws SQLException { setParam(i, x); }
    @Override public void setTimestamp(int i, Timestamp x, Calendar cal) throws SQLException { setParam(i, x); }
    @Override public void setNull(int i, int sqlType, String typeName) throws SQLException { setParam(i, null); }
    @Override public void setURL(int i, URL x) throws SQLException { setParam(i, x.toString()); }
    @Override public void setRowId(int i, RowId x) throws SQLException {}
    @Override public void setNString(int i, String value) throws SQLException { setParam(i, value); }
    @Override public void setNCharacterStream(int i, Reader value, long length) throws SQLException {}
    @Override public void setNClob(int i, NClob value) throws SQLException {}
    @Override public void setClob(int i, Reader reader, long length) throws SQLException {}
    @Override public void setBlob(int i, InputStream inputStream, long length) throws SQLException {}
    @Override public void setNClob(int i, Reader reader, long length) throws SQLException {}
    @Override public void setSQLXML(int i, SQLXML xmlObject) throws SQLException {}
    @Override public void setObject(int i, Object x, int targetSqlType, int scaleOrLength) throws SQLException { setParam(i, x); }
    @Override public void setAsciiStream(int i, InputStream x, long length) throws SQLException {}
    @Override public void setBinaryStream(int i, InputStream x, long length) throws SQLException {}
    @Override public void setCharacterStream(int i, Reader reader, long length) throws SQLException {}
    @Override public void setAsciiStream(int i, InputStream x) throws SQLException {}
    @Override public void setBinaryStream(int i, InputStream x) throws SQLException {}
    @Override public void setCharacterStream(int i, Reader reader) throws SQLException {}
    @Override public void setNCharacterStream(int i, Reader value) throws SQLException {}
    @Override public void setClob(int i, Reader reader) throws SQLException {}
    @Override public void setBlob(int i, InputStream inputStream) throws SQLException {}
    @Override public void setNClob(int i, Reader reader) throws SQLException {}

    @Override
    public ResultSetMetaData getMetaData() throws SQLException {
//        Log.d("[pstsm] getMetaData");
        return new SsemWebResultSet(new java.util.ArrayList<>()).getMetaData();
    }

    @Override
    public ParameterMetaData getParameterMetaData() throws SQLException {
//        Log.d("[pstsm] getParameterMetaData");
        return null;
    }
}
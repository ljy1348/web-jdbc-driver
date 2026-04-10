package com.ssem.data;

import java.io.InputStream;
import java.io.Reader;
import java.math.BigDecimal;
import java.net.URL;
import java.sql.*;
import java.util.Calendar;
import java.util.List;
import java.util.Map;

public class SsemWebResultSet implements ResultSet {
    @Override
    public void close() throws SQLException {

    }

    @Override
    public boolean wasNull() throws SQLException {
        return false;
    }

    @Override
    public String getString(int columnIndex) throws SQLException {
        String colName = null;
        if (cursor >= 0 && cursor < rows.size()) {
            List<String> keys = new java.util.ArrayList<>(rows.get(cursor).keySet());
            if (columnIndex >= 1 && columnIndex <= keys.size()) colName = keys.get(columnIndex - 1);
        }
        return formatValue(getObject(columnIndex), colName);
    }

    @Override
    public boolean getBoolean(int columnIndex) throws SQLException {
        return false;
    }

    @Override
    public byte getByte(int columnIndex) throws SQLException {
        return 0;
    }

    @Override
    public short getShort(int columnIndex) throws SQLException {
        return 0;
    }

    @Override
    public int getInt(int columnIndex) throws SQLException {
        Object val = getObject(columnIndex);
        if (val instanceof Number) return ((Number) val).intValue();
        if (val instanceof String) { try { return Integer.parseInt((String) val); } catch (NumberFormatException e) { return 0; } }
        return 0;
    }

    @Override
    public long getLong(int columnIndex) throws SQLException {
        Object val = getObject(columnIndex);
        if (val instanceof Number) return ((Number) val).longValue();
        if (val instanceof String) { try { return Long.parseLong((String) val); } catch (NumberFormatException e) { return 0; } }
        return 0;
    }

    @Override
    public float getFloat(int columnIndex) throws SQLException {
        Object val = getObject(columnIndex);
        if (val instanceof Number) return ((Number) val).floatValue();
        if (val instanceof String) { try { return Float.parseFloat((String) val); } catch (NumberFormatException e) { return 0; } }
        return 0;
    }

    @Override
    public double getDouble(int columnIndex) throws SQLException {
        Object val = getObject(columnIndex);
        if (val instanceof Number) return ((Number) val).doubleValue();
        if (val instanceof String) { try { return Double.parseDouble((String) val); } catch (NumberFormatException e) { return 0; } }
        return 0;
    }

    @Override
    public BigDecimal getBigDecimal(int columnIndex, int scale) throws SQLException {
        return null;
    }

    @Override
    public byte[] getBytes(int columnIndex) throws SQLException {
        return new byte[0];
    }

    @Override
    public Date getDate(int columnIndex) throws SQLException {
        return null;
    }

    @Override
    public Time getTime(int columnIndex) throws SQLException {
        return null;
    }

    @Override
    public Timestamp getTimestamp(int columnIndex) throws SQLException {
        return null;
    }

    @Override
    public InputStream getAsciiStream(int columnIndex) throws SQLException {
        return null;
    }

    @Override
    public InputStream getUnicodeStream(int columnIndex) throws SQLException {
        return null;
    }

    @Override
    public InputStream getBinaryStream(int columnIndex) throws SQLException {
        return null;
    }

    @Override
    public boolean getBoolean(String columnLabel) throws SQLException {
        Object val = get(columnLabel);
        if (val instanceof Boolean) return (Boolean) val;
        if (val instanceof Number) return ((Number) val).intValue() != 0;
        if (val instanceof String) return "1".equals(val) || "true".equalsIgnoreCase((String) val) || "yes".equalsIgnoreCase((String) val);
        return false;
    }

    @Override
    public byte getByte(String columnLabel) throws SQLException {
        return 0;
    }

    @Override
    public short getShort(String columnLabel) throws SQLException {
        return 0;
    }

    @Override
    public long getLong(String columnLabel) throws SQLException {
        Object val = get(columnLabel);
        if (val instanceof Number) return ((Number) val).longValue();
        if (val instanceof String) { try { return Long.parseLong((String) val); } catch (NumberFormatException e) { return 0; } }
        return 0;
    }

    @Override
    public float getFloat(String columnLabel) throws SQLException {
        Object val = get(columnLabel);
        if (val instanceof Number) return ((Number) val).floatValue();
        if (val instanceof String) { try { return Float.parseFloat((String) val); } catch (NumberFormatException e) { return 0; } }
        return 0;
    }

    @Override
    public double getDouble(String columnLabel) throws SQLException {
        Object val = get(columnLabel);
        if (val instanceof Number) return ((Number) val).doubleValue();
        if (val instanceof String) { try { return Double.parseDouble((String) val); } catch (NumberFormatException e) { return 0; } }
        return 0;
    }

    @Override
    public BigDecimal getBigDecimal(String columnLabel, int scale) throws SQLException {
        return null;
    }

    @Override
    public byte[] getBytes(String columnLabel) throws SQLException {
        return new byte[0];
    }

    @Override
    public Date getDate(String columnLabel) throws SQLException {
        return null;
    }

    @Override
    public Time getTime(String columnLabel) throws SQLException {
        return null;
    }

    @Override
    public Timestamp getTimestamp(String columnLabel) throws SQLException {
        return null;
    }

    @Override
    public InputStream getAsciiStream(String columnLabel) throws SQLException {
        return null;
    }

    @Override
    public InputStream getUnicodeStream(String columnLabel) throws SQLException {
        return null;
    }

    @Override
    public InputStream getBinaryStream(String columnLabel) throws SQLException {
        return null;
    }

    @Override
    public SQLWarning getWarnings() throws SQLException {
        return null;
    }

    @Override
    public void clearWarnings() throws SQLException {

    }

    @Override
    public String getCursorName() throws SQLException {
        return "";
    }

    @Override
    public ResultSetMetaData getMetaData() throws SQLException {
        final List<String> cols = new java.util.ArrayList<>();
        if (!rows.isEmpty()) {
            cols.addAll(rows.get(0).keySet());
        } else if (cursor >= 0 && cursor < rows.size()) {
            cols.addAll(rows.get(cursor).keySet());
        }
        return new ResultSetMetaData() {
            @Override public int getColumnCount() throws SQLException { return cols.size(); }
            @Override public String getColumnName(int col) throws SQLException { return col > 0 && col <= cols.size() ? cols.get(col - 1) : ""; }
            @Override public String getColumnLabel(int col) throws SQLException { return getColumnName(col); }
            @Override public int getColumnType(int col) throws SQLException { return java.sql.Types.VARCHAR; }
            @Override public String getColumnTypeName(int col) throws SQLException { return "VARCHAR"; }
            @Override public String getTableName(int col) throws SQLException { return ""; }
            @Override public String getSchemaName(int col) throws SQLException { return ""; }
            @Override public String getCatalogName(int col) throws SQLException { return ""; }
            @Override public int getColumnDisplaySize(int col) throws SQLException { return 255; }
            @Override public int getPrecision(int col) throws SQLException { return 0; }
            @Override public int getScale(int col) throws SQLException { return 0; }
            @Override public int isNullable(int col) throws SQLException { return ResultSetMetaData.columnNullable; }
            @Override public boolean isAutoIncrement(int col) throws SQLException { return false; }
            @Override public boolean isCaseSensitive(int col) throws SQLException { return false; }
            @Override public boolean isSearchable(int col) throws SQLException { return true; }
            @Override public boolean isCurrency(int col) throws SQLException { return false; }
            @Override public boolean isSigned(int col) throws SQLException { return false; }
            @Override public boolean isReadOnly(int col) throws SQLException { return true; }
            @Override public boolean isWritable(int col) throws SQLException { return false; }
            @Override public boolean isDefinitelyWritable(int col) throws SQLException { return false; }
            @Override public String getColumnClassName(int col) throws SQLException { return "java.lang.String"; }
            @Override public <T> T unwrap(Class<T> iface) throws SQLException { return null; }
            @Override public boolean isWrapperFor(Class<?> iface) throws SQLException { return false; }
        };
    }

    @Override
    public Object getObject(int columnIndex) throws SQLException {
        if (cursor < 0 || cursor >= rows.size()) return null;
        Map<String, Object> row = rows.get(cursor);
        List<String> keys = new java.util.ArrayList<>(row.keySet());
        if (columnIndex < 1 || columnIndex > keys.size()) return null;
        return row.get(keys.get(columnIndex - 1));
    }

    @Override
    public Object getObject(String columnLabel) throws SQLException {
        return get(columnLabel);
    }

    @Override
    public int findColumn(String columnLabel) throws SQLException {
        return 0;
    }

    @Override
    public Reader getCharacterStream(int columnIndex) throws SQLException {
        return null;
    }

    @Override
    public Reader getCharacterStream(String columnLabel) throws SQLException {
        return null;
    }

    @Override
    public BigDecimal getBigDecimal(int columnIndex) throws SQLException {
        return null;
    }

    @Override
    public BigDecimal getBigDecimal(String columnLabel) throws SQLException {
        return null;
    }

    @Override
    public boolean isBeforeFirst() throws SQLException {
        return cursor < 0 && !rows.isEmpty();
    }

    @Override
    public boolean isAfterLast() throws SQLException {
        return cursor >= rows.size() && !rows.isEmpty();
    }

    @Override
    public boolean isFirst() throws SQLException {
        return cursor == 0;
    }

    @Override
    public boolean isLast() throws SQLException {
        return cursor == rows.size() - 1;
    }

    @Override
    public void beforeFirst() throws SQLException {
        cursor = -1;
    }

    @Override
    public void afterLast() throws SQLException {
        cursor = rows.size();
    }

    @Override
    public boolean first() throws SQLException {
        cursor = 0;
        return !rows.isEmpty();
    }

    @Override
    public boolean last() throws SQLException {
        cursor = rows.size() - 1;
        return !rows.isEmpty();
    }

    @Override
    public int getRow() throws SQLException {
        return cursor + 1;
    }

    @Override
    public boolean absolute(int row) throws SQLException {
        if (row > 0) {
            cursor = row - 1;
        } else if (row < 0) {
            cursor = rows.size() + row;
        }
        return cursor >= 0 && cursor < rows.size();
    }

    @Override
    public boolean relative(int r) throws SQLException {
        cursor += r;
        if (cursor < 0) cursor = -1;
        return cursor >= 0 && cursor < rows.size();
    }

    @Override
    public boolean previous() throws SQLException {
        cursor--;
        return cursor >= 0 && cursor < rows.size();
    }

    @Override
    public void setFetchDirection(int direction) throws SQLException {

    }

    @Override
    public int getFetchDirection() throws SQLException {
        return 0;
    }

    @Override
    public void setFetchSize(int rows) throws SQLException {

    }

    @Override
    public int getFetchSize() throws SQLException {
        return 0;
    }

    @Override
    public int getType() throws SQLException {
        return 0;
    }

    @Override
    public int getConcurrency() throws SQLException {
        return 0;
    }

    @Override
    public boolean rowUpdated() throws SQLException {
        return false;
    }

    @Override
    public boolean rowInserted() throws SQLException {
        return false;
    }

    @Override
    public boolean rowDeleted() throws SQLException {
        return false;
    }

    @Override
    public void updateNull(int columnIndex) throws SQLException {

    }

    @Override
    public void updateBoolean(int columnIndex, boolean x) throws SQLException {

    }

    @Override
    public void updateByte(int columnIndex, byte x) throws SQLException {

    }

    @Override
    public void updateShort(int columnIndex, short x) throws SQLException {

    }

    @Override
    public void updateInt(int columnIndex, int x) throws SQLException {

    }

    @Override
    public void updateLong(int columnIndex, long x) throws SQLException {

    }

    @Override
    public void updateFloat(int columnIndex, float x) throws SQLException {

    }

    @Override
    public void updateDouble(int columnIndex, double x) throws SQLException {

    }

    @Override
    public void updateBigDecimal(int columnIndex, BigDecimal x) throws SQLException {

    }

    @Override
    public void updateString(int columnIndex, String x) throws SQLException {

    }

    @Override
    public void updateBytes(int columnIndex, byte[] x) throws SQLException {

    }

    @Override
    public void updateDate(int columnIndex, Date x) throws SQLException {

    }

    @Override
    public void updateTime(int columnIndex, Time x) throws SQLException {

    }

    @Override
    public void updateTimestamp(int columnIndex, Timestamp x) throws SQLException {

    }

    @Override
    public void updateAsciiStream(int columnIndex, InputStream x, int length) throws SQLException {

    }

    @Override
    public void updateBinaryStream(int columnIndex, InputStream x, int length) throws SQLException {

    }

    @Override
    public void updateCharacterStream(int columnIndex, Reader x, int length) throws SQLException {

    }

    @Override
    public void updateObject(int columnIndex, Object x, int scaleOrLength) throws SQLException {

    }

    @Override
    public void updateObject(int columnIndex, Object x) throws SQLException {

    }

    @Override
    public void updateNull(String columnLabel) throws SQLException {

    }

    @Override
    public void updateBoolean(String columnLabel, boolean x) throws SQLException {

    }

    @Override
    public void updateByte(String columnLabel, byte x) throws SQLException {

    }

    @Override
    public void updateShort(String columnLabel, short x) throws SQLException {

    }

    @Override
    public void updateInt(String columnLabel, int x) throws SQLException {

    }

    @Override
    public void updateLong(String columnLabel, long x) throws SQLException {

    }

    @Override
    public void updateFloat(String columnLabel, float x) throws SQLException {

    }

    @Override
    public void updateDouble(String columnLabel, double x) throws SQLException {

    }

    @Override
    public void updateBigDecimal(String columnLabel, BigDecimal x) throws SQLException {

    }

    @Override
    public void updateString(String columnLabel, String x) throws SQLException {

    }

    @Override
    public void updateBytes(String columnLabel, byte[] x) throws SQLException {

    }

    @Override
    public void updateDate(String columnLabel, Date x) throws SQLException {

    }

    @Override
    public void updateTime(String columnLabel, Time x) throws SQLException {

    }

    @Override
    public void updateTimestamp(String columnLabel, Timestamp x) throws SQLException {

    }

    @Override
    public void updateAsciiStream(String columnLabel, InputStream x, int length) throws SQLException {

    }

    @Override
    public void updateBinaryStream(String columnLabel, InputStream x, int length) throws SQLException {

    }

    @Override
    public void updateCharacterStream(String columnLabel, Reader reader, int length) throws SQLException {

    }

    @Override
    public void updateObject(String columnLabel, Object x, int scaleOrLength) throws SQLException {

    }

    @Override
    public void updateObject(String columnLabel, Object x) throws SQLException {

    }

    @Override
    public void insertRow() throws SQLException {

    }

    @Override
    public void updateRow() throws SQLException {

    }

    @Override
    public void deleteRow() throws SQLException {

    }

    @Override
    public void refreshRow() throws SQLException {

    }

    @Override
    public void cancelRowUpdates() throws SQLException {

    }

    @Override
    public void moveToInsertRow() throws SQLException {

    }

    @Override
    public void moveToCurrentRow() throws SQLException {

    }

    @Override
    public Statement getStatement() throws SQLException {
        return null;
    }

    @Override
    public Object getObject(int columnIndex, Map<String, Class<?>> map) throws SQLException {
        return null;
    }

    @Override
    public Ref getRef(int columnIndex) throws SQLException {
        return null;
    }

    @Override
    public Blob getBlob(int columnIndex) throws SQLException {
        return null;
    }

    @Override
    public Clob getClob(int columnIndex) throws SQLException {
        return null;
    }

    @Override
    public Array getArray(int columnIndex) throws SQLException {
        return null;
    }

    @Override
    public Object getObject(String columnLabel, Map<String, Class<?>> map) throws SQLException {
        return null;
    }

    @Override
    public Ref getRef(String columnLabel) throws SQLException {
        return null;
    }

    @Override
    public Blob getBlob(String columnLabel) throws SQLException {
        return null;
    }

    @Override
    public Clob getClob(String columnLabel) throws SQLException {
        return null;
    }

    @Override
    public Array getArray(String columnLabel) throws SQLException {
        return null;
    }

    @Override
    public Date getDate(int columnIndex, Calendar cal) throws SQLException {
        return null;
    }

    @Override
    public Date getDate(String columnLabel, Calendar cal) throws SQLException {
        return null;
    }

    @Override
    public Time getTime(int columnIndex, Calendar cal) throws SQLException {
        return null;
    }

    @Override
    public Time getTime(String columnLabel, Calendar cal) throws SQLException {
        return null;
    }

    @Override
    public Timestamp getTimestamp(int columnIndex, Calendar cal) throws SQLException {
        return null;
    }

    @Override
    public Timestamp getTimestamp(String columnLabel, Calendar cal) throws SQLException {
        return null;
    }

    @Override
    public URL getURL(int columnIndex) throws SQLException {
        return null;
    }

    @Override
    public URL getURL(String columnLabel) throws SQLException {
        return null;
    }

    @Override
    public void updateRef(int columnIndex, Ref x) throws SQLException {

    }

    @Override
    public void updateRef(String columnLabel, Ref x) throws SQLException {

    }

    @Override
    public void updateBlob(int columnIndex, Blob x) throws SQLException {

    }

    @Override
    public void updateBlob(String columnLabel, Blob x) throws SQLException {

    }

    @Override
    public void updateClob(int columnIndex, Clob x) throws SQLException {

    }

    @Override
    public void updateClob(String columnLabel, Clob x) throws SQLException {

    }

    @Override
    public void updateArray(int columnIndex, Array x) throws SQLException {

    }

    @Override
    public void updateArray(String columnLabel, Array x) throws SQLException {

    }

    @Override
    public RowId getRowId(int columnIndex) throws SQLException {
        return null;
    }

    @Override
    public RowId getRowId(String columnLabel) throws SQLException {
        return null;
    }

    @Override
    public void updateRowId(int columnIndex, RowId x) throws SQLException {

    }

    @Override
    public void updateRowId(String columnLabel, RowId x) throws SQLException {

    }

    @Override
    public int getHoldability() throws SQLException {
        return 0;
    }

    @Override
    public boolean isClosed() throws SQLException {
        return false;
    }

    @Override
    public void updateNString(int columnIndex, String nString) throws SQLException {

    }

    @Override
    public void updateNString(String columnLabel, String nString) throws SQLException {

    }

    @Override
    public void updateNClob(int columnIndex, NClob nClob) throws SQLException {

    }

    @Override
    public void updateNClob(String columnLabel, NClob nClob) throws SQLException {

    }

    @Override
    public NClob getNClob(int columnIndex) throws SQLException {
        return null;
    }

    @Override
    public NClob getNClob(String columnLabel) throws SQLException {
        return null;
    }

    @Override
    public SQLXML getSQLXML(int columnIndex) throws SQLException {
        return null;
    }

    @Override
    public SQLXML getSQLXML(String columnLabel) throws SQLException {
        return null;
    }

    @Override
    public void updateSQLXML(int columnIndex, SQLXML xmlObject) throws SQLException {

    }

    @Override
    public void updateSQLXML(String columnLabel, SQLXML xmlObject) throws SQLException {

    }

    @Override
    public String getNString(int columnIndex) throws SQLException {
        return "";
    }

    @Override
    public String getNString(String columnLabel) throws SQLException {
        return "";
    }

    @Override
    public Reader getNCharacterStream(int columnIndex) throws SQLException {
        return null;
    }

    @Override
    public Reader getNCharacterStream(String columnLabel) throws SQLException {
        return null;
    }

    @Override
    public void updateNCharacterStream(int columnIndex, Reader x, long length) throws SQLException {

    }

    @Override
    public void updateNCharacterStream(String columnLabel, Reader reader, long length) throws SQLException {

    }

    @Override
    public void updateAsciiStream(int columnIndex, InputStream x, long length) throws SQLException {

    }

    @Override
    public void updateBinaryStream(int columnIndex, InputStream x, long length) throws SQLException {

    }

    @Override
    public void updateCharacterStream(int columnIndex, Reader x, long length) throws SQLException {

    }

    @Override
    public void updateAsciiStream(String columnLabel, InputStream x, long length) throws SQLException {

    }

    @Override
    public void updateBinaryStream(String columnLabel, InputStream x, long length) throws SQLException {

    }

    @Override
    public void updateCharacterStream(String columnLabel, Reader reader, long length) throws SQLException {

    }

    @Override
    public void updateBlob(int columnIndex, InputStream inputStream, long length) throws SQLException {

    }

    @Override
    public void updateBlob(String columnLabel, InputStream inputStream, long length) throws SQLException {

    }

    @Override
    public void updateClob(int columnIndex, Reader reader, long length) throws SQLException {

    }

    @Override
    public void updateClob(String columnLabel, Reader reader, long length) throws SQLException {

    }

    @Override
    public void updateNClob(int columnIndex, Reader reader, long length) throws SQLException {

    }

    @Override
    public void updateNClob(String columnLabel, Reader reader, long length) throws SQLException {

    }

    @Override
    public void updateNCharacterStream(int columnIndex, Reader x) throws SQLException {

    }

    @Override
    public void updateNCharacterStream(String columnLabel, Reader reader) throws SQLException {

    }

    @Override
    public void updateAsciiStream(int columnIndex, InputStream x) throws SQLException {

    }

    @Override
    public void updateBinaryStream(int columnIndex, InputStream x) throws SQLException {

    }

    @Override
    public void updateCharacterStream(int columnIndex, Reader x) throws SQLException {

    }

    @Override
    public void updateAsciiStream(String columnLabel, InputStream x) throws SQLException {

    }

    @Override
    public void updateBinaryStream(String columnLabel, InputStream x) throws SQLException {

    }

    @Override
    public void updateCharacterStream(String columnLabel, Reader reader) throws SQLException {

    }

    @Override
    public void updateBlob(int columnIndex, InputStream inputStream) throws SQLException {

    }

    @Override
    public void updateBlob(String columnLabel, InputStream inputStream) throws SQLException {

    }

    @Override
    public void updateClob(int columnIndex, Reader reader) throws SQLException {

    }

    @Override
    public void updateClob(String columnLabel, Reader reader) throws SQLException {

    }

    @Override
    public void updateNClob(int columnIndex, Reader reader) throws SQLException {

    }

    @Override
    public void updateNClob(String columnLabel, Reader reader) throws SQLException {

    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T getObject(int columnIndex, Class<T> type) throws SQLException {
        Object val = getObject(columnIndex);
        if (val == null) return null;
        if (type.isInstance(val)) return type.cast(val);
        if (type == String.class) return (T) String.valueOf(val);
        if (type == Long.class && val instanceof Number) return (T) Long.valueOf(((Number) val).longValue());
        if (type == Integer.class && val instanceof Number) return (T) Integer.valueOf(((Number) val).intValue());
        if (type == Double.class && val instanceof Number) return (T) Double.valueOf(((Number) val).doubleValue());
        if (type == BigDecimal.class && val instanceof Number) return (T) BigDecimal.valueOf(((Number) val).doubleValue());
        return (T) val;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T getObject(String columnLabel, Class<T> type) throws SQLException {
        Object val = get(columnLabel);
        if (val == null) return null;
        if (type.isInstance(val)) return type.cast(val);
        if (type == String.class) return (T) String.valueOf(val);
        if (type == Long.class && val instanceof Number) return (T) Long.valueOf(((Number) val).longValue());
        if (type == Integer.class && val instanceof Number) return (T) Integer.valueOf(((Number) val).intValue());
        if (type == Double.class && val instanceof Number) return (T) Double.valueOf(((Number) val).doubleValue());
        if (type == BigDecimal.class && val instanceof Number) return (T) BigDecimal.valueOf(((Number) val).doubleValue());
        return (T) val;
    }

    @Override
    public <T> T unwrap(Class<T> iface) throws SQLException {
        return null;
    }

    @Override
    public boolean isWrapperFor(Class<?> iface) throws SQLException {
        return false;
    }

    private final List<Map<String, Object>> rows;
    private int cursor = -1; // 현재 행 위치

    public SsemWebResultSet(List<Map<String, Object>> rows) {
        this.rows = rows;
    }

    // 1. 다음 줄로 이동 (데이터가 있으면 true)
    @Override
    public boolean next() throws SQLException {
        cursor++;
        return cursor < rows.size();
    }

    // 2. 문자열 값 추출 (TABLE_NAME, COLUMN_NAME 등)
    @Override
    public String getString(String columnLabel) throws SQLException {
        return formatValue(get(columnLabel), columnLabel);
    }

    // 3. 숫자 값 추출 (DATA_TYPE, ORDINAL_POSITION 등)
    @Override
    public int getInt(String columnLabel) throws SQLException {
        Object val = get(columnLabel);
        if (val instanceof Number) return ((Number) val).intValue();
        return 0;
    }

    // Unix timestamp 감지 및 변환 (컬럼명이 dtm/dt/date/at 으로 끝날 때만)
    private static final long UNIX_SEC_MIN = 1_000_000_000L;
    private static final long UNIX_SEC_MAX = 2_999_999_999L;
    private static final long UNIX_MS_MIN  = 1_000_000_000_000L;
    private static final long UNIX_MS_MAX  = 2_999_999_999_999L;
    private static final java.time.format.DateTimeFormatter TS_FMT =
        java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private boolean isTimestampColumn(String colName) {
        if (colName == null) return false;
        String lower = colName.toLowerCase();
        return lower.endsWith("dtm") || lower.endsWith("_dt") || lower.endsWith("date") || lower.endsWith("_at");
    }

    private String formatValue(Object val, String colName) {
        if (val == null) return null;
        if (!isTimestampColumn(colName)) return val instanceof String ? (String) val : String.valueOf(val);
        long num;
        if (val instanceof Number) {
            num = ((Number) val).longValue();
        } else if (val instanceof String) {
            String s = (String) val;
            if (s.length() != 10 && s.length() != 13) return s;
            try { num = Long.parseLong(s); } catch (NumberFormatException e) { return s; }
        } else {
            return String.valueOf(val);
        }
        java.time.Instant instant = null;
        if (num >= UNIX_SEC_MIN && num <= UNIX_SEC_MAX) {
            instant = java.time.Instant.ofEpochSecond(num);
        } else if (num >= UNIX_MS_MIN && num <= UNIX_MS_MAX) {
            instant = java.time.Instant.ofEpochMilli(num);
        }
        if (instant != null) {
            return java.time.LocalDateTime.ofInstant(instant, java.time.ZoneId.systemDefault()).format(TS_FMT);
        }
        return String.valueOf(val);
    }

    // 대소문자 무관하게 Map에서 꺼내기 위한 헬퍼
    private Object get(String label) {
        if (cursor < 0 || cursor >= rows.size()) return null;
        // API 응답 키가 소문자일지 대문자일지 모르니 둘 다 체크하는 게 안전합니다.
        Map<String, Object> row = rows.get(cursor);
        Object val = row.get(label);
        if (val == null) val = row.get(label.toUpperCase());
        if (val == null) val = row.get(label.toLowerCase());
        return val;
    }

    // 나머지 100여개 메서드는 Alt+Enter -> Implement Methods로 깡통 생성!
}
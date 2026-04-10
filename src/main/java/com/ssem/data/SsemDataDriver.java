package com.ssem.data;

import java.sql.*;
import java.util.Properties;
import java.util.logging.Logger;

public class SsemDataDriver implements Driver {

    // (필수) DataGrip이 클래스를 로드할 때 스스로를 등록하도록 하는 정적 블록
    static {
        try {
            DriverManager.registerDriver(new SsemDataDriver());
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // DataGrip이 연결을 시도할 때 호출하는 진짜 진입점 (여기만 신경 쓰면 됩니다)
    @Override
    public Connection connect(String url, Properties info) throws SQLException {
        if (!acceptsURL(url)) {
            return null;
        }

        String id = info.getProperty("user");
        String pw = info.getProperty("password");

        // 여기서부터 SsemWebConnection으로 바톤 터치
        SsemWebConnection realConnection = new SsemWebConnection(url, id, pw);
        return (Connection) java.lang.reflect.Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                (proxy, method, args) -> {
//                    Log.d("[CONNECTION] " + method.getName() + " called with args: " + (args != null ? java.util.Arrays.toString(args) : "[]"));
                    try {
                        return method.invoke(realConnection, args);
                    } catch (java.lang.reflect.InvocationTargetException e) {
                        throw e.getCause();
                    }
                }
        );
    }

    @Override
    public boolean acceptsURL(String url) throws SQLException {
        return url != null && (url.startsWith("jdbc:adminweb:") || url.startsWith("https://") || url.startsWith("http://"));
    }

    /* ==========================================================
       아래부터는 쳐다볼 필요 없는 '깡통' 메서드 구간입니다.
       ========================================================== */

    @Override
    public DriverPropertyInfo[] getPropertyInfo(String url, Properties info) throws SQLException {
        return new DriverPropertyInfo[0]; // 빈 배열 리턴
    }

    @Override
    public int getMajorVersion() {
        return 3;
    }

    @Override
    public int getMinorVersion() {
        return 3;
    }

    @Override
    public boolean jdbcCompliant() {
        return false; // 완벽한 JDBC 구현체가 아니므로 false
    }

    @Override
    public Logger getParentLogger() throws SQLFeatureNotSupportedException {
        // 지원하지 않는다고 에러를 던지는 게 JDBC 표준 깡통 처리법입니다.
        throw new SQLFeatureNotSupportedException();
    }
}
package com.ssem.data;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.sql.*;
import java.util.Arrays;
import java.util.Properties;
import java.util.logging.Logger;

public class SsemMariaWrapperDriver implements Driver {

    private Driver mariadbDriver;

    static {
        try {
            DriverManager.registerDriver(new SsemMariaWrapperDriver());
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public SsemMariaWrapperDriver() {
        try {
            mariadbDriver = (Driver) Class.forName("org.mariadb.jdbc.Driver").getDeclaredConstructor().newInstance();
        } catch (Exception e) {
//            Log.d("[MARIA-DB-META] Failed to load MariaDB Driver: " + e.getMessage());
        }
    }

    @Override
    public Connection connect(String url, Properties info) throws SQLException {
        if (!acceptsURL(url)) {
            return null;
        }

        // URL 변환 (jdbc:ssem-mariadb: -> jdbc:mariadb:)
        String realUrl = url.replaceFirst("jdbc:ssem-mariadb:", "jdbc:mariadb:");
        
//        Log.d("SsemMariaWrapperDriver connecting to: " + realUrl);
        
        // DriverManager 대신 직접 Driver 인스턴스를 통해 연결
        Connection realConnection;
        if (mariadbDriver != null) {
            realConnection = mariadbDriver.connect(realUrl, info);
        } else {
            realConnection = DriverManager.getConnection(realUrl, info);
        }

        if (realConnection == null) {
            return null;
        }

        // Connection Proxy 생성
        return (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                (proxy, method, args) -> {
//                    Log.d("[MARIA-DB-CONN] " + method.getName() + " called with args: " + (args != null ? Arrays.toString(args) : "[]"));
                    if ("getMetaData".equals(method.getName())) {
                        DatabaseMetaData realMetaData = (DatabaseMetaData) method.invoke(realConnection, args);
                        // DatabaseMetaData Proxy 생성 (호출 로그 남기기)
                        return Proxy.newProxyInstance(
                                DatabaseMetaData.class.getClassLoader(),
                                new Class<?>[]{DatabaseMetaData.class},
                                (metaProxy, metaMethod, metaArgs) -> {
//                                    Log.d("[MARIA-DB-META] " + metaMethod.getName() + " called with args: " + (metaArgs != null ? Arrays.toString(metaArgs) : "[]"));
                                    try {
                                        return metaMethod.invoke(realMetaData, metaArgs);
                                    } catch (InvocationTargetException e) {
                                        throw e.getCause();
                                    }
                                }
                        );
                    }
                    try {
                        return method.invoke(realConnection, args);
                    } catch (InvocationTargetException e) {
                        throw e.getCause();
                    }
                }
        );
    }

    @Override
    public boolean acceptsURL(String url) throws SQLException {
        return url != null && url.startsWith("jdbc:ssem-mariadb:");
    }

    @Override
    public DriverPropertyInfo[] getPropertyInfo(String url, Properties info) throws SQLException {
        if (mariadbDriver != null) {
            return mariadbDriver.getPropertyInfo(url.replaceFirst("jdbc:ssem-mariadb:", "jdbc:mariadb:"), info);
        }
        return new DriverPropertyInfo[0];
    }

    @Override
    public int getMajorVersion() {
        return mariadbDriver != null ? mariadbDriver.getMajorVersion() : 1;
    }

    @Override
    public int getMinorVersion() {
        return mariadbDriver != null ? mariadbDriver.getMinorVersion() : 0;
    }

    @Override
    public boolean jdbcCompliant() {
        return mariadbDriver != null && mariadbDriver.jdbcCompliant();
    }

    @Override
    public Logger getParentLogger() throws SQLFeatureNotSupportedException {
        if (mariadbDriver != null) {
            return mariadbDriver.getParentLogger();
        }
        throw new SQLFeatureNotSupportedException();
    }
}
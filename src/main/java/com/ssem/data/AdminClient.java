package com.ssem.data;

import java.util.List;
import java.util.Map;

public interface AdminClient {

    List<String> getSchemas();

    List<Map<String, Object>> sendQuery(String target, String query);

    List<Map<String, Object>> getMetaData(String target, String query);

}

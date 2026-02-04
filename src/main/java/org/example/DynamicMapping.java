package org.example;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;

public class DynamicMapping {

    public static void main(String[] args) {
        TestDto dto = new TestDto();
        dto.arrivalBranch = "adana";
        dto.departureBranch = "istanbul";
        dto.numberOfPackages = 5;
        dto.trackingCode = "123223245";


        String mappingJsonConfig = "{\n" +
                "  \"trackingEvent\": {\n" +
                "    \"location\": {\n" +
                "      \"arrivalBranch\": \"arrivalBranch\",\n" +
                "      \"departureBranch\": \"departureBranch\"\n" +
                "    },\n" +
                "    \"packageInfo\":{\n" +
                "      \"numOfPackages\":\"numberOfPackages\"\n" +
                "    },\n" +
                "    \"date\":\"[Util.getCurrentDateStrFormat1]\"\n" +
                "  }\n" +
                "}";
        ObjectMapper mapper = new ObjectMapper();
        try {
            Map<String, Object> map = mapper.readValue(mappingJsonConfig, new TypeReference<>() {
            });
            List<Field> fields = Arrays.asList(TestDto.class.getDeclaredFields());
            traverseMap(map, fields, dto);

            System.out.println(map.size());
            System.out.println(mapper.writeValueAsString(map));
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }

    }

    private static void traverseMap(Map<String, Object> map, List<Field> fields, TestDto dto) {
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            if (entry.getValue() instanceof LinkedHashMap) {
                traverseMap((LinkedHashMap) entry.getValue(), fields, dto);
            } else {
                String value = (String) entry.getValue();
                if (value.startsWith("[") && value.endsWith("]")) {
                    try {
                        String[] classAndMethodNames = value.replace("[", "").
                                replace("]", "").replace("(", "")
                                .replace(")", "").split("\\.");
                        String classPath = "org.example.".concat(classAndMethodNames[0]);
                        Class<?> aClass = Class.forName(classPath);
                        Method aMethod = aClass.getMethod(classAndMethodNames[1]);
                        Object result = aMethod.invoke(null);
                        entry.setValue(result);
                    } catch (ClassNotFoundException | NoSuchMethodException | IllegalAccessException |
                             InvocationTargetException e) {
                        throw new RuntimeException(e);
                    }
                } else {
                    Optional<Field> fieldOpt = fields.stream().filter(field -> value.contains(field.getName())).findFirst();
                    fieldOpt.ifPresent(field -> {
                        try {
                            entry.setValue(field.get(dto));
                        } catch (IllegalAccessException e) {
                            throw new RuntimeException(e);
                        }
                    });
                }
            }
        }
    }
}

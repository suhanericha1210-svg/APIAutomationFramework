package com.api.test;

import com.api.test.mappings.response.User;
import com.api.test.util.JsonComparatorUtil;
import com.api.test.util.PojoComparatorUtil;
import com.api.test.util.StreamingUtil;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class CompareTwoUsersResponseTest {

    String baseUrl = "https://jsonplaceholder.typicode.com";

    // Call User 1 API
    Response response1 = RestAssured
            .given()
            .when()
            .get(baseUrl + "/users/1")
            .then()
            .statusCode(200)
            .extract()
            .response();

    // Call User 2 API
    Response response2 = RestAssured
            .given()
            .when()
            .get(baseUrl + "/users/2")
            .then()
            .statusCode(200)
            .extract()
            .response();

    @Test
    public void compareUser1AndUser2UsingUtility() {

        Assert.assertEquals(response1.statusCode(), 200);
        Assert.assertEquals(response2.statusCode(), 200);

        Map<String, Object> user1 = response1.jsonPath().getMap("$");
        Map<String, Object> user2 = response2.jsonPath().getMap("$");

        JsonComparatorUtil comparator = new JsonComparatorUtil();
        List<String> differences = comparator.compare(user1, user2);

        // Print all differences
        for (String diff : differences) {
            System.out.println(diff);
        }

        // Assertion logic
        Assert.assertFalse(differences.isEmpty(),
                "Expected differences between User1 and User2, but found none!");
    }

    @Test
    public void CompareTwoUsersUsingComparator() {

        Map<String, Object> user1 = response1.jsonPath().getMap("$");
        Map<String, Object> user2 = response2.jsonPath().getMap("$");

        compareMaps(user1, user2, "");

    }

    @Test
    public void compareUser1AndUser2DirectApproach() {

        // Convert JSON to Map
        Map<String, Object> user1 = response1.jsonPath().getMap("$");
        Map<String, Object> user2 = response2.jsonPath().getMap("$");

        // Basic sanity checks
        Assert.assertNotEquals(user1.get("id"), user2.get("id"), "User IDs should be different");

        // Compare top-level fields (example)
        Assert.assertNotEquals(user1.get("name"), user2.get("name"));
        Assert.assertNotEquals(user1.get("username"), user2.get("username"));
        Assert.assertNotEquals(user1.get("email"), user2.get("email"));

        // Compare nested fields - address.city
        Map<String, Object> address1 = (Map<String, Object>) user1.get("address");
        Map<String, Object> address2 = (Map<String, Object>) user2.get("address");

        Assert.assertNotEquals(address1.get("city"), address2.get("city"));

        // Compare company.name
        Map<String, Object> company1 = (Map<String, Object>) user1.get("company");
        Map<String, Object> company2 = (Map<String, Object>) user2.get("company");

        Assert.assertNotEquals(company1.get("name"), company2.get("name"));

        System.out.println("Comparison completed successfully.");
    }


    //Reflection utility works for any Mapping class
    @Test
    public void compareUser1AndUser2UsingPojoReflectionUtility() throws IllegalAccessException {
        User user1 = response1.as(User.class);
        User user2 = response2.as(User.class);

        List<String> diffs = PojoComparatorUtil.compare(user1, user2);

        for (String diff : diffs) {
            System.out.println(diff);
        }

    }

    @Test
    public void compareUser1AndUser2UsingPojoGenericApproach() throws IllegalAccessException {
        User user1 = response1.as(User.class);
        User user2 = response2.as(User.class);

        List<String> diffs = new ArrayList<>();

        if (user1 == null || user2 == null) {
            diffs.add("User null mismatch");
        }

        if (user1.getId() != user2.getId()) {
            diffs.add("Mismatch at id : " + user1.getId() + " vs " + user2.getId());
        }

        if (!Objects.equals(user1.getName(), user2.getName())) {
            diffs.add("Mismatch at name : " + user1.getName() + " vs " + user2.getName());
        }

        // Nested object
        compareAddress(user1.getAddress(), user2.getAddress(), "address", diffs);
        System.out.println(diffs);

    }

    private static void compareAddress(User.Address a1, User.Address a2,
                                       String path, List<String> diffs) {

        if (a1 == null && a2 == null) return;
        if (a1 == null || a2 == null) {
            diffs.add("Null mismatch at " + path);
            return;
        }

        if (!Objects.equals(a1.getCity(), a2.getCity())) {
            diffs.add("Mismatch at " + path + ".city : "
                    + a1.getCity() + " vs " + a2.getCity());
        }
    }




        private void compareMaps(Map<String,Object> map1, Map<String,Object> map2, String path){
          for(String key: map1.keySet()){
              String currentPath = path.isEmpty() ? key : path+ "." +key;
              Object val1 = map1.get(key);
              Object val2 = map2.get(key);

              if(val1==null && val2==null){
                  continue;
              }
              else if (val1==null || val2==null){
                  System.out.println("Difference in response at "+currentPath+":"+val1+" vs "+val2);
              }

              if(val1 instanceof Map && val2 instanceof Map){
                  compareMaps((Map<String,Object>) val1,(Map<String,Object>) val2, currentPath);
              }
              else if(val1 instanceof List && val2 instanceof List){
                  compareList((List<Object>) val1,(List<Object>) val2, currentPath);
              }
              else if (!val1.equals(val2)) {
                  System.out.println("Difference in response at "+currentPath+":"+val1+" vs "+val2);
              }
          }

          for(String key: map2.keySet()){
              String currentPath = path.isEmpty()? key : path+"."+key;

              if(!map1.containsKey(key)){
                  System.out.println("Extra key presnt in response2 at path " +currentPath);

              }
          }
        }

        public void compareList(List<Object> list1, List<Object> list2, String path){
            int minSize = Math.min(list1.size(), list2.size());
            for(int i=0;i<minSize;i++){
                Object val1 = list1.get(i);
                Object val2 = list2.get(i);
                String currentPath = path + "["+i+"]";

                if(val1 instanceof Map && val2 instanceof Map){
                    compareMaps((Map<String,Object>) val1,(Map<String,Object>) val2,currentPath);
                }
                else if(!Objects.equals(val1,val2)){
                    System.out.println("Difference in response at "+currentPath+":"+val1+" vs "+val2);
                }
            }

        }

        @Test
        public void testLargeData() throws Exception {
            try {
                StreamingUtil.processLargeJson(response1, User.class, user -> {
                    if (user.getId() <= 0) {
                        Assert.fail("Invalid user id found");
                    }
                });
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

        }
    }




import static io.restassured.RestAssured.given;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import io.restassured.response.Response;

public class ImplementBooker {
    String token;
    int idBooking;

    @BeforeClass
    public void create_token(){
        System.out.println("Create Token");
        String requestBody ="{\r\n" + //
                        "    \"username\" : \"admin\",\r\n" + //
                        "    \"password\" : \"password123\"\r\n" + //
                        "}";

         Response response=
                given()
                    .baseUri("https://restful-booker.herokuapp.com/auth")
                    .header("Content-Type", "application/json")
                    .header("accept", "application/json")
                    .body(requestBody)
                .when()
                    .post();
        token = response.jsonPath().getString("token");
    }

    @Test
    public void get_booking_ids(){
        given()
            .baseUri("https://restful-booker.herokuapp.com/booking")
            .header("accept", "application/json")
        .when()
            .get()
        .then()
            .statusCode(200)
            .log().all();
    }

    @Test
    public void get_booking(){
        given()
            .baseUri("https://restful-booker.herokuapp.com/booking/1")
             .header("accept", "application/json")
        .when()
            .get()
        .then()
            .statusCode(200)
            .log().all();
    }

    @Test
    public void create_booking(){
        System.out.println("Create Booking");
        String requestBody ="{\r\n" + //
                        "    \"firstname\" : \"Jim\",\r\n" + //
                        "    \"lastname\" : \"Brown\",\r\n" + //
                        "    \"totalprice\" : 111,\r\n" + //
                        "    \"depositpaid\" : true,\r\n" + //
                        "    \"bookingdates\" : {\r\n" + //
                        "        \"checkin\" : \"2018-01-01\",\r\n" + //
                        "        \"checkout\" : \"2019-01-01\"\r\n" + //
                        "    },\r\n" + //
                        "    \"additionalneeds\" : \"Breakfast\"\r\n" + //
                        "}";
        Response response = given()
            .baseUri("https://restful-booker.herokuapp.com/booking")
            .header("Content-Type", "application/json")
            .body(requestBody)
        .when()
            .post();
        
        idBooking=response.jsonPath().get("bookingid");
        System.out.println("Response"+response.asPrettyString());
        System.out.println("Name"+response.jsonPath().get("booking.firstname"));
        Assert.assertEquals(response.statusCode(),200,  "Status code should be 200");
        Assert.assertTrue(response.jsonPath().get("booking.firstname").equals("Jim"), "First Name harus Jim");
    }

    @Test (dependsOnMethods = {"create_booking"},priority = 1)
    public void update_booking(){
        System.out.println("Update Booking");
        String requestBody ="{\r\n" + //
                        "    \"firstname\" : \"James\",\r\n" + //
                        "    \"lastname\" : \"Brown\",\r\n" + //
                        "    \"totalprice\" : 111,\r\n" + //
                        "    \"depositpaid\" : true,\r\n" + //
                        "    \"bookingdates\" : {\r\n" + //
                        "        \"checkin\" : \"2018-01-01\",\r\n" + //
                        "        \"checkout\" : \"2019-01-01\"\r\n" + //
                        "    },\r\n" + //
                        "    \"additionalneeds\" : \"Breakfast\"\r\n" + //
                        "}";
         Response response = given()
            .baseUri("https://restful-booker.herokuapp.com/booking/"+idBooking)
            .header("Content-Type", "application/json")
            .header("Accept", "application/json")
            .header( "Cookie", "token=" + token)
            .body(requestBody)
            .log().all()
        .when()
            .put();
        

        System.out.println("Response"+response.asPrettyString());
        Assert.assertEquals(response.statusCode(),200,  "Status code should be 200");
        Assert.assertTrue(response.jsonPath().get("firstname").equals("James"), "First Name Upadate Menjadi James");

    }

    @Test (priority = 2)
    public void partial_update_booking(){
        System.out.println("Partial Update Booking");
        String requestBody = "{\r\n" + //
                        "    \"firstname\" : \"James\",\r\n" + //
                        "    \"lastname\" : \"Brown\"\r\n" + //
                        "}";
         Response response = given()
            .baseUri("https://restful-booker.herokuapp.com/booking/"+idBooking)
            .header("Content-Type", "application/json")
            .header("Accept", "application/json")
            .header( "Cookie", "token=" + token)
            .body(requestBody)
        .when()
            .patch();

        System.out.println("Response"+response);
        Assert.assertEquals(response.statusCode(),200,  "Status code should be 200");
        Assert.assertTrue(response.jsonPath().get("firstname").equals("James"), "First Name Upadate Menjadi James");
    }

    @Test (dependsOnMethods = {"create_booking"},priority = 3)
    public void delete_booking(){
        System.out.println("Delete Booking");
       
        Response response= given()
            .baseUri("https://restful-booker.herokuapp.com/booking/"+idBooking)
            .header("Content-Type", "application/json")
            .header( "Cookie", "token= " + token)
        .when()
            .delete();
         Assert.assertEquals(response.statusCode(), 201, "Status code should be 201");


    }

}

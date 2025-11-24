import java.net.HttpURLConnection;
import java.net.URL;
import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import java.util.Scanner;

//Retrieve weather data from the app- backend logic will fetch the latest weather.
//GUI will display retrieved data to the user.
public class WeatherApp {
    //fetch weather data from 'x' location.
    public static JSONObject getweatherdata(String location){
        //Get location coords using geolocation API.
        JSONArray locationdata=getLocationData(location);


        //lattitude and longitude positions 
        JSONObject positions = (JSONObject) locationdata.get(0);
        double lattitude= (double) positions.get("latitude");
        double longitude= (double) positions.get("longitude");

        //build the API request URL with latitude and longitude.
        String urlstring ="https://api.open-meteo.com/v1/forecast?"+
        "latitude="+lattitude+"&longitude="+longitude+
        "&hourly=temperature_2m,weather_code,wind_speed_10m,relative_humidity_2m&timezone=America%2FNew_York&wind_speed_unit=mph&temperature_unit=fahrenheit";


        try{
         //Call api and get repsonse.
         HttpURLConnection connection = fetchApiResponse(urlstring);
        //Check response status: 
        // 200(success)
        // 400(bad request, unauthorized, forbidden,conlict, not found)
        // 500(Interal server error, not implemented, bad gateway, serivce unavailable, gateway timeout, netowrk timeout)
        if(connection.getResponseCode()!=200){
            System.out.println("Error: Could not connect to given API...");
            return null;
        }
        //Store JSON Data reults
        StringBuilder JSONresults = new StringBuilder();
        Scanner scan = new Scanner(connection.getInputStream());
        while(scan.hasNext()){
            //Store into string builder
            JSONresults.append(scan.nextLine());
        }
        //Close scanner
        scan.close();
        connection.disconnect();

        //Parse the data
        JSONParser parser = new JSONParser();
        JSONObject resulJsonObject = (JSONObject)parser.parse(String.valueOf(JSONresults));
        
        //Retrieve hourly data
        JSONObject hourly = (JSONObject) resulJsonObject.get("hourly");

        //Get current index of current hours to get the current hours data
        JSONArray time = (JSONArray) hourly.get("time");
        int index = findIndexOfCurrentTime(time);

        //Get current index of current temperature to get the current temperature data
        JSONArray tempdata = (JSONArray) hourly.get("temperature_2m");
        double temperature = (double) tempdata.get(index);

        //Get current index of current weather to get the current weather data
        JSONArray weatherdata = (JSONArray) hourly.get("weather_code");
        String weather = weathercode((long)weatherdata.get(index));

        //Get current index of current Humidity to get the current humidity data
        JSONArray humiditydata = (JSONArray)hourly.get("relative_humidity_2m");
        long humidity = (long) humiditydata.get(index);

        //Get current index of current Humidity to get the current humidity data
        JSONArray winddata = (JSONArray)hourly.get("wind_speed_10m");
        double windspeed = (double) winddata.get(index);

        //build weather data from json object data to use in front end
        JSONObject weatherbuilder = new JSONObject();
        weatherbuilder.put("temperature",temperature);
        weatherbuilder.put("Weather Conditions",weather);
        weatherbuilder.put("Humidity",humidity);
        weatherbuilder.put("WindSpeed",windspeed);
        return weatherbuilder;


        }catch(Exception e){
        e.printStackTrace();
        }

        return null;
    }

    //retrieves geographic coords for a location name.
    public static JSONArray getLocationData(String locationname){
        //Replace any whitespace in location name to + to adhere to API request formatting.
       locationname = locationname.replaceAll(" ","+");

       //build API url with location parameters.
       String urlString = "https://geocoding-api.open-meteo.com/v1/search?name=" + locationname +"&count=10&language=en&format=json";

       try{
        //Call api and get a response...
        HttpURLConnection conn = fetchApiResponse(urlString);

        //Check response status: 
        // 200(success)
        // 400(bad request, unauthorized, forbidden,conlict, not found)
        // 500(Interal server error, not implemented, bad gateway, serivce unavailable, gateway timeout, netowrk timeout)
        if(conn.getResponseCode()!=200){
            System.out.println("Error: API Connection Failed... ");
            return null;
        }
        else{
            //store API results
            StringBuilder resultJSOStringBuilder = new StringBuilder();
            Scanner scanner = new Scanner(conn.getInputStream());

            //read and store jsn data into the string builder.
            while(scanner.hasNext()){
                resultJSOStringBuilder.append(scanner.nextLine());
            }

            scanner.close();
            conn.disconnect();

            //parse JSON String into a json obj
            JSONParser parser= new JSONParser();
            JSONObject resultobj =(JSONObject) parser.parse(String.valueOf(resultJSOStringBuilder));

            //get the list of locations the PAI generates from location name.
            JSONArray locationdata = (JSONArray) resultobj.get("results");


            return locationdata;
            
        }

       }catch(Exception e){
        e.printStackTrace();
       }
       //failed to exectute...
       return null;

    
}

    private static HttpURLConnection fetchApiResponse(String urlString){
        try{
            //Attempt to connect
            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();

            //request method to get
            conn.setRequestMethod("GET");

            //conn to the API
            conn.connect();
            return conn;
        } catch(Exception e){
            e.printStackTrace();
        }
        //connections failed...
        return null;

    }

    private static int findIndexOfCurrentTime(JSONArray timeList){
        String currenttime = getCurrentTime();

        //iterate through the time list and see what matches with our current time
        for(int i=0; i<timeList.size();i++){
            String time= (String) timeList.get(i);
            if(time.equalsIgnoreCase(currenttime)){
                //return index
                return i;
            }
        }

        return 0;

    }
    public static String getCurrentTime(){
        //get curernt date and time
        LocalDateTime currenDateTime = LocalDateTime.now();

        //formatting: YYYY-MM-DDT00:00 (API Formatting needs to be the same)
        DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH':00'");
        //format and print current time
        String formattedDate = currenDateTime.format(format);

        return formattedDate;
    }

    //convert the code into human readable weather conditions
    //0: clear
    //1,2,3 Mostly Clear, Partly Cloudy, Overcast
    //45,48 Fog and depositing rime fog
    //51,53,55 Drizzle: light, moderate, dense
    //56,57 Freezing Drizzle: light, dense
    //61,63,65 Rain: Slight, moderate, heavy
    //66,67 Freezing Rain: light, heavy
    //71,73,75 Snow fall: slight, moderate, heavy
    //77 Snow Grains
    //80,81,82 RainShowers: Slight, moderate, Violent
    //85,86 Snow Showers: Slight, heavy
    //95* Thunderstorms: Slight or moderate
    //96,99* Thunderstorms with hail: Slight, heavy
    //(*) Thunderstorm forecast with hail is only avaliable in central Europe
    private static String weathercode(long weathercode){
        String weathercondtion="";
        if(weathercode==0L){
            weathercondtion="clear";
        }
        else if(weathercode==1L){
            weathercondtion="Mostly Clear";
        }
        else if(weathercode==2L){
            weathercondtion="Partly Cloudy";
        }
        else if(weathercode==3L){
            weathercondtion="Overcast";
        }
        else if(weathercode==45L){
            weathercondtion="Fog";
        }
        else if(weathercode==48L){
            weathercondtion="Depositing Rime Fog";
        }
        else if(weathercode==51L){
            weathercondtion="Drizzle: Light";
        }
        else if(weathercode==53L){
            weathercondtion="Drizzle: Moderate";
        }
        else if(weathercode==55L){
            weathercondtion="Drizzle: Heavy";
        }
        else if(weathercode==56L){
            weathercondtion="Freezing Drizzle: Light";
        }
        else if(weathercode==57L){
            weathercondtion="Freezing Drizzle: Dense";
        }
        else if(weathercode==61L){
            weathercondtion="Rain: Slight";
        }
        else if(weathercode==63L){
            weathercondtion="Rain: Moderate";
        }
        else if(weathercode==65L){
            weathercondtion="Rain: Heavy";
        }
        else if(weathercode==66L){
            weathercondtion="Freezing Rain: Light";
        }
        else if(weathercode==67L){
            weathercondtion="Freezing Rain: Heavy";
        }
        else if(weathercode==71L){
            weathercondtion="Snow fall: Slight";
        }
        else if(weathercode==73L){
            weathercondtion="Snow fall: Moderate";
        }
        else if(weathercode==75L){
            weathercondtion="Snow fall: Heavy";
        }
        else if(weathercode==77L){
            weathercondtion="Snow Grains";
        }
        else if(weathercode==80L){
            weathercondtion="RainShowers: Slight";
        }
        else if(weathercode==81L){
            weathercondtion="RainShowers: Moderate";
        }
        else if(weathercode==82L){
            weathercondtion="RainShowers: Violent";
        }
        else if(weathercode==85L){
            weathercondtion="Snow Showers: Slight";
        }
        else if(weathercode==86L){
            weathercondtion="Snow Showers: Heavy";
        }
        else if(weathercode==95L){
            weathercondtion="Thunderstorms: Slight or moderate";
        }
        else if(weathercode==96L){
            weathercondtion="Thunderstorms with hail: Slight";
        }
        else if(weathercode==99L){
            weathercondtion="Thunderstorms with hail: Violent";
        }

        return weathercondtion;
    }
    
}

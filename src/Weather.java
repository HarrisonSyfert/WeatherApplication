import java.awt.Cursor;
import java.awt.Font;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import org.json.simple.JSONObject;

import java.io.File;
import javax.swing.JLabel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;


public class Weather extends JFrame {

    private JSONObject weatherdata;


    public Weather(){
        super("Weather App");

        setDefaultCloseOperation(EXIT_ON_CLOSE);

        setSize(450,650);

        setLocationRelativeTo(null);

        setLayout(null);

        setResizable(false);

        addGuiComponenets();

    }

    private void addGuiComponenets(){
        //Search field
        JTextField searchTextField = new JTextField();
        //Set the location and size of componenet
        searchTextField.setBounds(15,15,350,40);
        //Change the font and style
        searchTextField.setFont(new Font("Dialog",Font.BOLD,24));

        add(searchTextField);

        //Weather image
        JLabel weatherImages = new JLabel(loadImage("C:\\Users\\harri\\Downloads\\JavaPractice\\WeatherApplication\\Assets\\cloudy.png"));
        weatherImages.setBounds(0,125,450,217);
        add(weatherImages);

        //Tempurature text
        JLabel temptext = new JLabel(" 60 F");
        temptext.setBounds(0,350,450,54);
        temptext.setFont(new Font("Dialog",Font.BOLD,48));

        //Centering the text
        temptext.setHorizontalAlignment(SwingConstants.CENTER);
        add(temptext);

        //Weather Condition Description
        JLabel conditions = new JLabel("Cloudy");
        conditions.setBounds(0,405,450,36);
        conditions.setFont(new Font("Dialog",Font.PLAIN,32));
        conditions.setHorizontalAlignment(SwingConstants.CENTER);
        add(conditions);

        //Humidity image
        JLabel humid = new JLabel(loadImage("C:\\Users\\harri\\Downloads\\JavaPractice\\WeatherApplication\\Assets\\humidity.png"));
        humid.setBounds(15,500,74,66);
        add(humid);

        //humidity text
        JLabel humidtext = new JLabel("<html><b>Humidity</b> 100%</html>");
        humidtext.setBounds(90,500,85,55);
        humidtext.setFont(new Font("Dialog",Font.PLAIN,16));
        add(humidtext);

        //windspeed image
        JLabel windspeed = new JLabel(loadImage("C:\\Users\\harri\\Downloads\\JavaPractice\\WeatherApplication\\Assets\\windspeed.png"));
        windspeed.setBounds(220,500,74,66);
        add(windspeed);

        //windspeed text
        JLabel windspeedtext = new JLabel("<html><b> WindSpeed:</b> 15mph/h</html>");
        windspeedtext.setBounds(310,500,85,55);
        windspeedtext.setFont(new Font("Dialog",Font.PLAIN,14));
        add(windspeedtext);

        //Search Location
        JButton searchButton = new JButton(loadImage("C:\\Users\\harri\\Downloads\\JavaPractice\\WeatherApplication\\Assets\\search.png"));

        //Changes the cursor when hovering over the button
        searchButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        searchButton.setBounds(375,13,45,45);
        searchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                //get location from user
                String userInput = searchTextField.getText();

                //remove whitespaces to ensure valind input
                if(userInput.replaceAll("\\s", "").length()<=0){
                    return;
                }

                //retrieve weather data
                weatherdata= WeatherApp.getweatherdata(userInput);

                //update weather image
                String weatherCondition = (String) weatherdata.get("Weather Conditions");

                //Update the image based on the weather condition.

                switch(weatherCondition){
                    case "clear" :
                        weatherImages.setIcon(loadImage("C:\\Users\\harri\\Downloads\\JavaPractice\\WeatherApplication\\Assets\\clear.png"));
                        break;
                    case "Mostly Clear":
                    case "Partly Cloudy":
                        weatherImages.setIcon(loadImage("C:\\Users\\harri\\Downloads\\JavaPractice\\WeatherApplication\\Assets\\Partlycloudy.png"));
                        break;
                    case "Overcast": 
                        weatherImages.setIcon(loadImage("C:\\Users\\harri\\Downloads\\JavaPractice\\WeatherApplication\\Assets\\cloudy.png"));
                    case "Fog":
                    case "Depositing Rime Fog":
                        weatherImages.setIcon(loadImage("C:\\Users\\harri\\Downloads\\JavaPractice\\WeatherApplication\\Assets\\Fog.png"));
                    case "Drizzle: Light":
                    case "Drizzle: Moderate":
                    case "Drizzle: Heavy":
                        weatherImages.setIcon(loadImage("C:\\Users\\harri\\Downloads\\JavaPractice\\WeatherApplication\\Assets\\Drizzle.png"));
                    case "Freezing Drizzle: Light":
                    case "Freezing Drizzle: Dense":
                        weatherImages.setIcon(loadImage("C:\\Users\\harri\\Downloads\\JavaPractice\\WeatherApplication\\Assets\\FreezingDrizzle.png"));
                    case "Rain: Slight":
                    case "Rain: Moderate":
                    case "Rain: Heavy":
                        weatherImages.setIcon(loadImage("C:\\Users\\harri\\Downloads\\JavaPractice\\WeatherApplication\\Assets\\rain.png"));
                    case "Freezing Rain: Light":
                    case "Freezing Rain: Heavy":
                        weatherImages.setIcon(loadImage("C:\\Users\\harri\\Downloads\\JavaPractice\\WeatherApplication\\Assets\\freezingrain.png"));
                    case "Snow fall: Slight":
                    case "Snow fall: Moderate":
                    case "Snow fall: Heavy":
                    case "Snow Grains":
                        weatherImages.setIcon(loadImage("C:\\Users\\harri\\Downloads\\JavaPractice\\WeatherApplication\\Assets\\snow.png"));
                    case "RainShowers: Slight":
                    case "RainShowers: Moderate":
                    case "RainShowers: Violent":
                        weatherImages.setIcon(loadImage("C:\\Users\\harri\\Downloads\\JavaPractice\\WeatherApplication\\Assets\\rain.png"));
                    case "Snow Showers: Slight":
                    case "Snow Showers: Heavy":
                        weatherImages.setIcon(loadImage("C:\\Users\\harri\\Downloads\\JavaPractice\\WeatherApplication\\Assets\\snow.png"));
                    case "Thunderstorms with hail: Slight":
                    case "Thunderstorms with hail: Violent":
                    case "Thunderstorms: Slight or moderate":
                        weatherImages.setIcon(loadImage("C:\\Users\\harri\\Downloads\\JavaPractice\\WeatherApplication\\Assets\\thunderstorm.png"));
                    
                }

                //update temperature text
                double temperature = (double) weatherdata.get("temperature");
                temptext.setText(temperature+"F");

                //update weather condition text
                conditions.setText(weatherCondition);

                //update humidity text
                long humidity = (long) weatherdata.get("Humidity");
                humidtext.setText("<html><b>Humidity</b>\n"+ humidity+"%</html>");

                // update windspeed text
                double windspeed = (double) weatherdata.get("WindSpeed");
                windspeedtext.setText("<html><b>Windspeed</b>\n"+ windspeed+"mp/h</html>");


            }
        });
        add(searchButton);
  
    }

    //Used to create images in the GUI
    private ImageIcon loadImage(String pathing){
        try{
            //read the image file path fiven
            BufferedImage image = ImageIO.read(new File(pathing));

            //returns image icon so that components can render

            return new ImageIcon(image);
        }catch(IOException e){
            e.printStackTrace();
        }

        System.out.println("Pathing couldn't be found...");
        return null;

    }

}
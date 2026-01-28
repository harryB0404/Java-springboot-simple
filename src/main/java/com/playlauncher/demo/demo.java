package com.playlauncher.demo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import org.springframework.context.annotation.Bean;
import java.io.IOException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.io.FileReader;
import java.io.FileWriter;

@RestController
@SpringBootApplication
public class demo {

    public static void main(String[] args) {
        SpringApplication.run(demo.class, args);
    }
    
    static class Playlists {
        private String name;
        private String info;
        private String rate;
        private List<Videos> clips;
        public Playlists(String name, String info, String rate, List<Videos> clips) {
            this.name = name;
            this.info = info;
            this.rate = rate;
            this.clips = clips;
        }

    }

    static class Videos {
        private String title;
        private String link;
        public Videos(String title, String link) {
            this.title = title;
            this.link = link;
        }
    }
    @Service
    static class PlaylistService {
        private List<Playlists> playlists = new ArrayList<>();

        public void setPlaylists(List<Playlists> newPlaylists) {
            this.playlists = newPlaylists;
        }

        public List<Playlists> getPlaylists() {
            return new ArrayList<>(playlists);
        }
    }
    @RestController
    static class DemoController {
        private final PlaylistService playlistService;

        public DemoController(PlaylistService playlistService) {
            this.playlistService = playlistService;
        }

        @GetMapping("/hello")
        public ResponseEntity<String> hello() {
            List<Playlists> list = playlistService.getPlaylists();
            if (list.isEmpty()) {
                // Fallback: Read from file if no in-memory data
                list = read_playlists();
            }
            String content = print_playlists(list);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.TEXT_HTML);
            return ResponseEntity.ok().headers(headers).body(content);
        }
    }
    @Bean
    static CommandLineRunner consoleRunner(PlaylistService playlistService) {
        return args -> {
            Thread.sleep(1500);
            List<Playlists> playlists = playlists_input();
            write_playlists(playlists);
            playlistService.setPlaylists(playlists); 
            System.out.println("Input complete. Access http://localhost:5000/hello to view on website.");
        };
    }




    public static int selectInRange(String prompt, int min, int max) {
        Scanner input = new Scanner(System.in);
        String choiceStr;
        int choice;
        do {
            System.out.println(prompt);
            choiceStr = input.nextLine().trim();
            if (!choiceStr.matches("-?\\d+")) {
                System.out.println("We don't have option '" + choiceStr + "', please select again!");
                continue;
            }
            
            try {
                choice = Integer.parseInt(choiceStr);
                if (choice < min) {
                    System.out.println("The option '" + choiceStr + "' looks like my balance, please select again!");
                }
                else if (choice > max) {
                    System.out.println("My laptop cant handle '" + choiceStr + "', please select again!");
                }
                else {
                    break;
                }
            } catch (NumberFormatException e){
                System.out.println("We don't have option '" + choiceStr + "', please select again!");
            }
            } while (true);
        
        return choice;
        }



    public static Videos video_input(int i, Scanner input) {
        System.out.println("Enter video " + i + " Title: ");
        String title = input.nextLine();
        System.out.println("Enter video " + i + " Link : ");
        String link = input.nextLine();
        Videos video = new Videos(title, link);
        return video;

    }

    public static List<Videos> videos_input(int i, Scanner input) {

        List<Videos> videos = new ArrayList<>();
        int total = selectInRange("Please enter the amount of videos: ", 1, 99999999);
        for (int j = 1; j < total + 1; j +=1) {
            Videos video = video_input(j, input);
            videos.add(video);

        }
        return videos;

    }
    
    public static Playlists playlist_input(int i, Scanner input) {
        System.out.println("Enter playlists " + i + " Name: ");
        String name = input.nextLine();
        System.out.println("Enter playlists " + i + " Info: ");
        String info = input.nextLine();
        System.out.println("Enter playlists " + i + " Rate: ");
        String rate = input.nextLine();
        List<Videos> clips = videos_input(i, input);
        Playlists playlist = new Playlists(name, info, rate, clips);
        return playlist;


    }

    public static List<Playlists> playlists_input() {
        Scanner input = new Scanner(System.in);
        List<Playlists> playlists = new ArrayList<>();
        System.out.println("");
        System.out.println("");
        System.out.println("***********************************");
        System.out.println("**--------- C R E A T E ---------**");
        System.out.println("**------- P L A Y L I S T -------**");
        System.out.println("***********************************");
        System.out.println(" ");
        int total = selectInRange("Please enter the amount of playlists: ", 1, 99999999);
        for (int i = 1; i < total + 1; i +=1){
            System.out.println("-----------------------------------");
            System.out.println("------- P L A Y L I S T   "+i+" -------");
            System.out.println("------------ I N P U T ------------");
            System.out.println("-----------------------------------");
            Playlists playlist = playlist_input(i, input);
            playlists.add(playlist);
        }
        return playlists;

    }

    public static void write_videos(int i, List<Playlists> list){
        String filename = "video" + i + ".txt";
        List<Videos> videos = list.get(i).clips;
        try (BufferedWriter f = new BufferedWriter(new FileWriter(filename))){
            int total = videos.size();
            f.write(String.valueOf(total));
            f.newLine();
            for (int j = 0; j < total; j += 1){
                f.write(videos.get(j).title);
                f.newLine();
                f.write(videos.get(j).link);
                f.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
    
    public static void write_playlists(List<Playlists> list) {
        try (BufferedWriter f = new BufferedWriter(new FileWriter("playlists.txt"))){
            int total = list.size();
            f.write(String.valueOf(total));
            f.newLine();
            for (int i = 0; i < total; i += 1){
                f.write(list.get(i).name);
                f.newLine();
                f.write(list.get(i).info);
                f.newLine();
                f.write(list.get(i).rate);
                f.newLine();
                f.write(String.valueOf(list.get(i).clips.size()));
                f.newLine();
                write_videos(i, list);
            }
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }


    public static List<Videos> read_videos(int i) {
        String filename = "video" + i + ".txt";
        List<Videos> lists = new ArrayList<>();
        try (BufferedReader f = new BufferedReader(new FileReader(filename))){
            String total1 = f.readLine();
            int total2 = Integer.parseInt(total1);
            for (int j = 0; j < total2; j += 1){
                String title = f.readLine();
                String link = f.readLine();
                Videos list = new Videos(title, link);
                lists.add(list);
            }

        } catch (IOException e){
            System.err.println("Error: ");
            
        }
        return lists;
    }

    public static List<Playlists> read_playlists() {
        List<Playlists> list = new ArrayList<>();
        try (BufferedReader f = new BufferedReader(new FileReader("playlists.txt"))){
            String total1 =  f.readLine();
            int total2 = Integer.parseInt(total1);
            for (int i =0; i < total2; i +=1){
                String name = f.readLine();
                String info = f.readLine();
                String rate = f.readLine();
                String nothinghere = f.readLine();
                List<Videos> clips = read_videos(i);
                Playlists list1 = new Playlists(name, info, rate, clips);
                list.add(list1);
            }


            
        } catch (IOException e) {
            System.err.println("Error");
        }
        return list;
    }

    public static String print_playlists(List<Playlists> list) {
        StringBuilder builder = new StringBuilder();
        builder.append("<html><body>");

        int total = list.size();
        builder.append("&nbsp;").append("&nbsp;").append("&nbsp;").append("&nbsp;").append("&nbsp;").append("&nbsp;").append("&nbsp;").append("&nbsp;").append("&nbsp;").append("&nbsp;").append(" H E L L O <br>")
            .append("&nbsp;").append("&nbsp;").append("&nbsp;").append("&nbsp;").append("&nbsp;").append("&nbsp;").append("&nbsp;").append("&nbsp;").append("&nbsp;").append("&nbsp;").append(" W O R L D !!! <br>")
            .append("<br>");

        for (int i = 0; i < total; i++) {
            int num = i + 1;
            builder.append("<br>")
                .append("-----------------------------------<br>").append("<br>")
                .append("Playlist ").append(num).append(" Name ").append(": ").append(list.get(i).name).append("<br>")
                .append("Playlist ").append(num).append(" Info ").append("&nbsp;").append("&nbsp;").append("&nbsp;").append(": ").append(list.get(i).info).append("<br>")
                .append("Playlist ").append(num).append(" Rate ").append("&nbsp;").append("&nbsp;").append(": ").append(list.get(i).rate).append("<br>")
                .append("Playlist ").append(num).append(" Videos amount : ").append(list.get(i).clips.size()).append("<br>")
                .append("&nbsp;").append("&nbsp;").append("&nbsp;").append("&nbsp;").append("&nbsp;").append("&nbsp;").append("&nbsp;").append("        V<br>");

            List<Videos> videos = list.get(i).clips;
            int totalVideos = videos.size();
            for (int j = 0; j < totalVideos; j++) {
                int numVideo = j + 1;
                builder.append("&nbsp;").append("&nbsp;").append("&nbsp;").append("&nbsp;").append("&nbsp;").append("&nbsp;").append("&nbsp;").append("&nbsp;").append("        |<br>")
                    .append("&nbsp;").append("&nbsp;").append("&nbsp;").append("&nbsp;").append("&nbsp;").append("&nbsp;").append("&nbsp;").append("&nbsp;").append("        |__Video ").append(numVideo).append(" Title : ").append(videos.get(j).title).append("<br>")
                    .append("&nbsp;").append("&nbsp;").append("&nbsp;").append("&nbsp;").append("&nbsp;").append("&nbsp;").append("&nbsp;").append("&nbsp;").append("        |__Video ").append(numVideo).append(" Link  : ").append(videos.get(j).link).append("<br>");
            }
        }

        builder.append("</body></html>");
        return builder.toString();
    }



    // public static void show_menu() {
    //     System.out.println("");
    //     System.out.println("");
    //     System.out.println("---------- Playlist Launcher ----------");
    //     System.out.println("Option 1 : Create Playlist");
    //     System.out.println("Option 2 : Show Playlist");
    //     System.out.println("Option 3 : Play Video");
    //     System.out.println("Option 4 : Edit Playlist");
    //     System.out.println("Option 5 : Edit Video");
    //     System.out.println("Option 6 : Save");
    //     System.out.println("Option 7 : Exit");
    
    // }

    // public static void menu_1(){


    // }

    
    // public static void main() {
    //     show_menu();
    //     do {
    //         int choice = selectInRange("Select your options (1-7)", 0, 7);
    //         if (choice == 1){
    //             menu_1();
    //         }
    //         else if (choice == 2){
    //             menu_2();
    //         }
    //         else if (choice == 3){
    //             menu_3();
    //         }
    //         else if (choice == 4){
    //             menu_4();
    //         }
    //         else if (choice == 5){
    //             menu_5();
    //         }
    //         else if (choice == 6){
    //             menu_6();
    //         }
    //         else if (choice == 7){
    //             menu_7();
    //         }
    //         else {
    //             main();
    //         }










    //     } while (true);




    }
    
    
        
    



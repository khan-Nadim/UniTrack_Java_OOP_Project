package com.unitrack;

import com.unitrack.service.University;
import com.unitrack.storage.FileStorage;
import com.unitrack.ui.ConsoleUI;

public class Main {
    public static void main(String[] args) {
        FileStorage storage = new FileStorage("data");
        try {
            University university = storage.loadOrCreate();
            new ConsoleUI(university).start();
            storage.save(university);
            System.out.println("\nData saved. Thank you for using UniTrack!");
        } catch (Exception e) {
            System.out.println("Could not start UniTrack: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

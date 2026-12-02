package org.meridianoutpost;


import org.meridianoutpost.model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        List<Item> items = new ArrayList<>();
        Item testItem = new ToolItem(1, "Hammer", "A tool for hammering nails", 10.0, 2.0, ItemType.TOOL, 5, HandType.MAIN_HAND, TechnologyTier.TIER1);
        items.add(testItem);
        Inventory testInventory = new Inventory(items);

        System.out.println("Welcome to Main!");
        System.out.println("What would you like to do?");
        String choice = input.nextLine();
        switch (choice) {
            case "show":
                System.out.println("Hej");
                for (Item item : testInventory.getItems()) {
                    System.out.println(item.getName() + " - " + item.getDescription() + " Value: " + item.getValue() + " Weight: " + item.getWeight() + " Item Type: " + item.getItemType())
                    ;
                }
            break;
        }
    }
}

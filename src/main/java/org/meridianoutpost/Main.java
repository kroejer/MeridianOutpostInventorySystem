package org.meridianoutpost;

import org.meridianoutpost.cli.InventoryCli;
import org.meridianoutpost.manager.InventoryManager;
import org.meridianoutpost.model.Inventory;
import org.meridianoutpost.repository.InventoryRepository;
import org.meridianoutpost.service.InventoryService;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        InventoryRepository repository = new InventoryRepository();
        InventoryService service = new InventoryService(repository);
        Inventory inventory = new Inventory(0.0, 40);
        InventoryManager inventoryManager = new InventoryManager(inventory);

        InventoryCli cli = new InventoryCli(input, service, inventoryManager);
        cli.run();
    }
}

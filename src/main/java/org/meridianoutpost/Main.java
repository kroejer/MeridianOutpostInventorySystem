package org.meridianoutpost;

import org.meridianoutpost.cli.InventoryCli;
import org.meridianoutpost.repository.InventoryRepository;
import org.meridianoutpost.service.InventoryService;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        InventoryRepository repository = new InventoryRepository();
        InventoryService service = new InventoryService(repository);
        InventoryCli cli = new InventoryCli(input, service);

        cli.run();
    }
}

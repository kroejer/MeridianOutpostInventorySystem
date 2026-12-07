package org.meridianoutpost;


import org.meridianoutpost.cli.InventoryCli;
import org.meridianoutpost.model.*;
import org.meridianoutpost.repository.InventoryRepository;
import org.meridianoutpost.service.InventoryService;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        InventoryRepository repository = new InventoryRepository();
        InventoryService service = new InventoryService(repository);
        try (Scanner input = new Scanner(System.in)) {
            new InventoryCli(input, service).run();
        }
    }
}

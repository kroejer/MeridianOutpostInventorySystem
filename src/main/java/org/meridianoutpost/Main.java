package org.meridianoutpost;

import org.meridianoutpost.cli.InventoryCli;
import org.meridianoutpost.repository.InventoryRepository;
import org.meridianoutpost.service.InventoryService;

import java.util.Scanner;

// Indgangspunkt for applikationen; opretter lagene og starter konsolbrugerfladen.
public class Main {
    public static void main(String[] args) {
        InventoryRepository repository = new InventoryRepository();
        InventoryService service = new InventoryService(repository);
        // try-with-resources sikrer, at Scanner lukkes automatisk ved afslutning
        try (Scanner input = new Scanner(System.in)) {
            new InventoryCli(input, service).run();
        }
    }
}

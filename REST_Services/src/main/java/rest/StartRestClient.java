package rest;

import org.model.Race;
import rest.client.RacesClient;

public class StartRestClient {
    public static void main(String[] args) {
        RacesClient client = new RacesClient();

        // 1. Get all races
        System.out.println("All races:");
        for (Race r : client.getAll()) {
            System.out.println(r);
        }

        // 2. Create a new race
        Race newRace = new Race(null, "1000cmc", "Test Race");
        Race created = client.create(newRace);
        System.out.println("Created race: " + created);

        // 3. Get by ID
        Race fetched = client.getById(created.getId());
        System.out.println("Fetched by ID: " + fetched);

        // 4. Update race
        fetched.setRaceName("Updated Race Name");
        Race updated = client.update(fetched.getId(), fetched);
        System.out.println("Updated race: " + updated);

        // 5. Delete race
        client.delete(updated.getId());
        System.out.println("Deleted race with ID: " + updated.getId());

        System.out.println("All races:");
        for (Race r : client.getAll()) {
            System.out.println(r);
        }
    }
}
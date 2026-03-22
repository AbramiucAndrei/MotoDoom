package org.services.rest;

import org.model.Race;
import org.persistence.RaceInterface;
import org.persistence.Repository;
import org.services.notification.ContestNotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/contest/races")
public class ContestRaceController {

    private static final String template = "Hello, %s!";

    @Autowired
    private RaceInterface raceRepo;
    @Autowired
    private ContestNotificationService contestNotificationService;

    private void notifyChanges(){
        List<Race> races = (List<Race>) raceRepo.getAll();
        contestNotificationService.racesUpdated(races.toArray(new Race[0]));
    }


    @RequestMapping("/greeting")
    public  String greeting(@RequestParam(value="name", defaultValue="World") String name) {
        return String.format(template, name);
    }

    @RequestMapping(method = RequestMethod.GET)
    public Iterable<Race> getAll(){
        System.out.println("get all races");
        return raceRepo.getAll();
    }

    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    public ResponseEntity<?> getById(@PathVariable Integer id) {
        System.out.println("get by id " + id);
        Race race = raceRepo.getById(id);
        if (race == null)
            return new ResponseEntity<String>("Race not found", HttpStatus.NOT_FOUND);
        else
            return new ResponseEntity<Race>(race, HttpStatus.OK);
    }

    @RequestMapping(method = RequestMethod.POST)
    public Race create(@RequestBody Race race){
        raceRepo.save(race);
        notifyChanges();
        return race;
    }

    @RequestMapping(value = "/{id}", method = RequestMethod.PUT)
    public Race update(@RequestBody Race race, @PathVariable Integer id){
        System.out.println("updating race");
        raceRepo.update(race);
        notifyChanges();
        return race;
    }

    @RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
    public ResponseEntity<?> delete(@PathVariable Integer id) {
        System.out.println("deleting race");
        try {
            raceRepo.delete(id);
            notifyChanges();
            return new ResponseEntity<Race>(HttpStatus.OK);
        } catch (Exception e) {
            System.out.println("Ctrl Delete race exception");
            return new ResponseEntity<String>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String userError(Exception e){return e.getMessage();}
}

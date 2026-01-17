package de.hnu;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Transactional
public class HelloService {
    
	@GetMapping("/greeting/{name}")
	public String sayHello(@PathVariable(value = "name") String name) {
		if (name == null) {
			return null;
		}
		return "Hello, "+name+" "+name;
	}

	public int sumUp(int a, int b) {
		if ((a >= 0) && (b >= 0)) {
			return a+b;
		}
		return 0;
	}

	// @GetMapping("/setup")
    // public void setup() {
    //     Student s = new Student(0, "Hermione", "Granger", "Wizardry", 1);
    //     Lecturer l = new Lecturer("Severus","Snape","Black Magic");
    //     Course c = new Course(0, "Magic Potions", 1, l);
    //     c.getParticipants().add(s);
    //     s.getCourses().add(c);

    //     em.persist(s);
    // }

	// @GetMapping("/students/{id}")
    // public Student getStudent(@PathVariable("id") long id) {
    //     return em.find(Student.class,id);
    // }

}
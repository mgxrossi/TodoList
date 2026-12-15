package fr.fms.TodoList;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class TodoListApplicationTests {

	@Test
	void contextLoads() {
	}

}

/*différence avec mon fichier test. @SpringBootTest démarre toute l'application 
contextLoads veut dire : « le contexte se charge ». Le « contexte », c'est l'ensemble des objets que Spring fabrique au démarrage.
La méthode est vide, et c'est voulu. Elle ne vérifie rien de précis, juste que l'app arrive à se charger */
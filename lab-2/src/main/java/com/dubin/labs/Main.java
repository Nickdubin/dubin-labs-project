package com.dubin.labs;

import com.dubin.labs.model.People;
import com.dubin.labs.repository.*;

import java.util.List;

public class Main {

    public static void main() {

        PropertiesService props = new PropertiesService();
        String url = props.get("database.url");
        String user = props.get("database.username");
        String password = props.get("database.password");
        String schema = props.get("database.schema");

        new DatabaseMigrator(url, user, password, schema).runMigrations();

        ConnectionFactory connectionFactory = new ConnectionFactory(url, user, password, schema);
        PeopleRepository repository = new JdbcPeopleRepository(connectionFactory.getDataSource());

        executeTest(repository);
    }

    private static void executeTest(PeopleRepository repository) {
        System.out.println("\n-1. Тестирование save(). Должен вернуться id созданных записей id\n");
        int id1 = repository.save(new People("Олег", 30));
        int id2 = repository.save(new People("Маша", 25));
        int id3 = repository.save(new People("Максим", 50));
        System.out.println("Олег id = " + id1);
        System.out.println("Маша id = " + id2);
        System.out.println("Максим id = " + id3);

        System.out.println("\n-2. Тестирование findById(). Для отсутствующей записи должен вернуться null\n");
        System.out.println("findById(" + id1 + ") = " + repository.findById(id1));
        System.out.println("\nПовторный вызов findById(" + id1 + ") = " + repository.findById(id1));
        System.out.println("\nfindById(999999) = " + repository.findById(999999));

        System.out.println("\n-3. Тестирование findByField().\n");
        System.out.println("findByField(\"Максим\") = " + repository.findByField("Максим"));
        System.out.println("\nПовторный вызов findByField(\"Максим\") = " + repository.findByField("Максим"));
        System.out.println("\nfindByField(\"тест\") = " + repository.findByField("тест"));

        System.out.println("\n-4. Тестирование findAll().\n");
        List<People> all = repository.findAll();
        all.forEach(System.out::println);
        System.out.println("\nПовторный вызов findAll().\n");
        all = repository.findAll();
        all.forEach(System.out::println);

        System.out.println("\n-5. Тестирование update()\n");
        System.out.println("До update(): " + repository.findById(id1) + "\n");
        People username1 = repository.findById(id1);
        username1.setAge(31);
        System.out.println("update(Олег age=31) = " + repository.update(username1));
        System.out.println("\nПосле update(): " + repository.findById(id1));
        username1.setAge(31);
        System.out.println("\nupdate(Олег age=31) = " + repository.update(username1));
        System.out.println("\nПосле повторного вызова update(): " + repository.findById(id1));
        System.out.println("\nПроверяем вызов update() с несуществующим id, должен вернуться false.\n");
        People testUsername = new People(999999, "тест", 100);
        System.out.println("update(тест) = " + repository.update(testUsername));

        System.out.println("\n-6. Тестируем deleteById().\n");
        System.out.println("До delete(id2=" + id2 + "):\n");
        repository.findAll().forEach(System.out::println);
        repository.deleteById(id2);
        System.out.println("\nПосле delete(id2=" + id2 + "):\n");
        repository.findAll().forEach(System.out::println);
        repository.deleteById(id2);
        System.out.println("\nПовторение delete(id2=" + id2 + "):\n");
        repository.findAll().forEach(System.out::println);
        System.out.println('\n');

        repository.deleteById(id1);
        repository.deleteById(id2);
        repository.deleteById(id3);
    }
}

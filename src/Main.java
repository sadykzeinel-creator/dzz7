import java.util.*;
import java.util.Scanner;

// 1. COMMAND PATTERN (Умный дом)

// Интерфейс команды
interface ICommand {
    void execute();
    void undo();
}

// Receiver: Light
class Light {
    void on() { System.out.println("Свет включен"); }
    void off() { System.out.println("Свет выключен"); }
}

// Receiver: Door
class Door {
    void open() { System.out.println("Дверь открыта"); }
    void close() { System.out.println("Дверь закрыта"); }
}

// Receiver: Thermostat
class Thermostat {
    private int temperature = 20;
    void increase() { temperature++; System.out.println("Температура: " + temperature); }
    void decrease() { temperature--; System.out.println("Температура: " + temperature); }
}

// Concrete Commands
class LightOnCommand implements ICommand {
    private Light light;
    LightOnCommand(Light light){ this.light = light; }
    public void execute() { light.on(); }
    public void undo() { light.off(); }
}

class LightOffCommand implements ICommand {
    private Light light;
    LightOffCommand(Light light){ this.light = light; }
    public void execute() { light.off(); }
    public void undo() { light.on(); }
}

class DoorOpenCommand implements ICommand {
    private Door door;
    DoorOpenCommand(Door door){ this.door = door; }
    public void execute() { door.open(); }
    public void undo() { door.close(); }
}

class DoorCloseCommand implements ICommand {
    private Door door;
    DoorCloseCommand(Door door){ this.door = door; }
    public void execute() { door.close(); }
    public void undo() { door.open(); }
}

class ThermostatUpCommand implements ICommand {
    private Thermostat thermo;
    ThermostatUpCommand(Thermostat t){ this.thermo = t; }
    public void execute() { thermo.increase(); }
    public void undo() { thermo.decrease(); }
}

class ThermostatDownCommand implements ICommand {
    private Thermostat thermo;
    ThermostatDownCommand(Thermostat t){ this.thermo = t; }
    public void execute() { thermo.decrease(); }
    public void undo() { thermo.increase(); }
}

// Invoker
class RemoteControl {
    private Stack<ICommand> history = new Stack<>();
    public void press(ICommand command) {
        command.execute();
        history.push(command);
    }
    public void undo() {
        if (!history.isEmpty()) {
            ICommand command = history.pop();
            command.undo();
        } else System.out.println("Нет команд для отмены");
    }
}

// 2. TEMPLATE METHOD PATTERN (Напитки)

abstract class Beverage {
    // Шаблонный метод
    public final void prepareRecipe() {
        boilWater();
        brew();
        pourInCup();
        if (customerWantsCondiments()) {
            addCondiments();
        }
    }
    void boilWater() { System.out.println("Кипятим воду"); }
    abstract void brew();
    void pourInCup() { System.out.println("Наливаем в чашку"); }
    abstract void addCondiments();
    boolean customerWantsCondiments() { return true; } // Hook
}

class Tea extends Beverage {
    void brew() { System.out.println("Завариваем чай"); }
    void addCondiments() { System.out.println("Добавляем лимон"); }
}

class Coffee extends Beverage {
    void brew() { System.out.println("Завариваем кофе"); }
    void addCondiments() { System.out.println("Добавляем сахар и молоко"); }
    boolean customerWantsCondiments() {
        Scanner sc = new Scanner(System.in);
        System.out.print("Добавки в кофе? (true/false): ");
        return sc.nextBoolean();
    }
}

// 3. MEDIATOR PATTERN (Чат)

interface IMediator {
    void sendMessage(String message, User sender);
    void addUser(User user);
}

class ChatRoom implements IMediator {
    private List<User> users = new ArrayList<>();
    public void addUser(User user) { users.add(user); }
    public void sendMessage(String message, User sender) {
        for (User u : users) {
            if (u != sender) u.receive(message);
        }
    }
}

class User {
    private String name;
    private IMediator chat;
    public User(String name, IMediator chat){ this.name = name; this.chat = chat; }
    public void send(String message) { chat.sendMessage(message, this); }
    public void receive(String message) { System.out.println(name + " получил: " + message); }
}

// CLIENT CODE

public class SmartHomeBeverageChatDemo {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("=== COMMAND PATTERN (Умный дом) ===");
        RemoteControl remote = new RemoteControl();
        Light light = new Light();
        Door door = new Door();
        Thermostat thermo = new Thermostat();

        remote.press(new LightOnCommand(light));
        remote.press(new DoorOpenCommand(door));
        remote.press(new ThermostatUpCommand(thermo));

        System.out.println("Отмена последней команды:");
        remote.undo();

        System.out.println("\n=== TEMPLATE METHOD PATTERN (Напитки) ===");
        Beverage tea = new Tea();
        Beverage coffee = new Coffee();

        System.out.println("\nГотовим чай:");
        tea.prepareRecipe();

        System.out.println("\nГотовим кофе:");
        coffee.prepareRecipe();

        System.out.println("\n=== MEDIATOR PATTERN (Чат) ===");
        ChatRoom chat = new ChatRoom();
        User alice = new User("Alice", chat);
        User bob = new User("Bob", chat);
        User charlie = new User("Charlie", chat);

        chat.addUser(alice);
        chat.addUser(bob);
        chat.addUser(charlie);

        alice.send("Привет всем!");
        bob.send("Привет, Alice!");
    }
}

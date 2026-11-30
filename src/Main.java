import java.util.Objects;

public class Main {
    public static void main(String[] args) {
        EmployeeBook book = new EmployeeBook();

        System.out.println("=== Проверка на пустом массиве ===");
        System.out.printf("Средняя зарплата: %.2f%n", book.calculateAverageSalary());
        System.out.println("Поиск по ID 1: " + book.getEmployeeById(1));

        System.out.println("\n=== Добавление 11 сотрудников ===");
        Employee[] candidates = {
                new Employee("Иванов Иван Иванович", 1, 120),
                new Employee("Петров Петр Петрович", 2, 150),
                new Employee("Сидорова Анна Сергеевна", 3, 250),
                new Employee("Кузнецов Алексей Дмитриевич", 1, 350),
                new Employee("Смирнова Елена Викторовна", 4, 420),
                new Employee("Попов Дмитрий Андреевич", 5, 85),
                new Employee("Васильева Ольга Николаевна", 2, 190),
                new Employee("Соколов Михаил Павлович", 3, 310),
                new Employee("Михайлова Мария Александровна", 4, 450),
                new Employee("Новиков Артем Игоревич", 5, 140),
                new Employee("Федоров Сергей Владимирович", 1, 200) // 11-й (не поместится)
        };

        for (Employee candidate : candidates) {
            boolean added = book.addEmployee(candidate);
            System.out.println("Добавление (" + candidate.getFullName() + "): " + added);
        }

        System.out.println("\n=== Список всех сотрудников ===");
        book.printAllEmployees();

        System.out.println("\n=== Средняя зарплата ===");
        System.out.printf("Средняя зарплата: %.2f руб.%n", book.calculateAverageSalary());

        System.out.println("\n=== Налоги (PROPORTIONAL) ===");
        book.printTaxes("PROPORTIONAL");

        System.out.println("\n=== Налоги (PROGRESSIVE) ===");
        book.printTaxes("PROGRESSIVE");

        System.out.println("\n=== Индексация зарплаты 1-го отдела на 10% ===");
        book.indexDepartmentSalary(1, 10);
        book.printAllEmployees();

        System.out.println("\n=== Первый сотрудник 3-го отдела с ЗП > 200 ===");
        book.findFirstEmployeeWithSalaryAbove(3, 200);

        System.out.println("\n=== Первые 2 сотрудника с ЗП < 150 ===");
        book.printEmployeesWithSalaryBelow(150, 2);

        System.out.println("\n=== Проверка наличия сотрудника по ЗП (equals) ===");
        Employee testSalaryExist = new Employee("Тест1", 1, 250);
        Employee testSalaryNotExist = new Employee("Тест2", 1, 999);
        System.out.println("Есть ли сотрудник с ЗП 250: " + book.containsEmployeeBySalary(testSalaryExist));
        System.out.println("Есть ли сотрудник с ЗП 999: " + book.containsEmployeeBySalary(testSalaryNotExist));

        System.out.println("\n=== Поиск сотрудника по ID ===");
        System.out.println("ID 3: " + book.getEmployeeById(3));
        System.out.println("ID 99: " + book.getEmployeeById(99));
    }
}

class Employee {
    private static int idCounter = 1;

    private final int id;
    private final String fullName;
    private int department;
    private double salary;

    public Employee(String fullName, int department, double salary) {
        this.id = idCounter++;
        this.fullName = fullName;
        this.department = department;
        this.salary = salary;
    }

    public int getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public int getDepartment() {
        return department;
    }

    public void setDepartment(int department) {
        this.department = department;
    }

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        this.salary = salary;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Employee employee = (Employee) o;
        return Double.compare(employee.salary, salary) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(salary);
    }

    @Override
    public String toString() {
        return String.format("ID: %d | ФИО: %s | Отдел: %d | Зарплата: %.2f руб.",
                id, fullName, department, salary);
    }

    public void printShortInfo() {
        System.out.printf("ФИО: %s | Зарплата: %.2f руб.%n", fullName, salary);
    }
}

class EmployeeBook {
    private final Employee[] employees = new Employee[10];

    public boolean addEmployee(Employee newEmployee) {
        for (int i = 0; i < employees.length; i++) {
            if (employees[i] == null) {
                employees[i] = newEmployee;
                return true;
            }
        }
        return false;
    }

    public void printAllEmployees() {
        for (Employee employee : employees) {
            if (employee != null) {
                System.out.println(employee);
            }
        }
    }

    public double calculateAverageSalary() {
        double sum = 0;
        int count = 0;
        for (Employee employee : employees) {
            if (employee == null) {
                break;
            }
            sum += employee.getSalary();
            count++;
        }
        return count == 0 ? 0 : sum / count;
    }

    public void printTaxes(String taxType) {
        for (Employee employee : employees) {
            if (employee == null) {
                continue;
            }
            double salary = employee.getSalary();
            double taxRate;

            switch (taxType) {
                case "PROPORTIONAL":
                    taxRate = 0.13;
                    break;
                case "PROGRESSIVE":
                    if (salary <= 150) {
                        taxRate = 0.13;
                    } else if (salary <= 350) {
                        taxRate = 0.17;
                    } else {
                        taxRate = 0.21;
                    }
                    break;
                default:
                    System.out.println("Неизвестный тип налога: " + taxType);
                    return;
            }

            double taxAmount = salary * taxRate;
            System.out.printf("%s — налог (%s): %.2f руб.%n",
                    employee.getFullName(), taxType, taxAmount);
        }
    }

    public void indexDepartmentSalary(int department, double percent) {
        for (Employee employee : employees) {
            if (employee == null || employee.getDepartment() != department) {
                continue;
            }
            double newSalary = employee.getSalary() * (1 + percent / 100.0);
            employee.setSalary(newSalary);
        }
    }

    public void findFirstEmployeeWithSalaryAbove(int department, double minSalary) {
        for (int i = 0; i < employees.length; i++) {
            Employee employee = employees[i];
            if (employee != null && employee.getDepartment() == department && employee.getSalary() > minSalary) {
                System.out.print("Порядковый номер в списке: " + (i + 1) + " | ");
                employee.printShortInfo();
                break;
            }
        }
    }

    public void printEmployeesWithSalaryBelow(double wage, int employeeNumber) {
        int i = 0;
        int foundCount = 0;

        while (i < employees.length) {
            if (foundCount >= employeeNumber) {
                break;
            }
            Employee employee = employees[i];
            if (employee != null && employee.getSalary() < wage) {
                employee.printShortInfo();
                foundCount++;
            }
            i++;
        }
    }

    public boolean containsEmployeeBySalary(Employee target) {
        if (target == null) {
            return false;
        }
        for (Employee employee : employees) {
            if (employee != null && employee.equals(target)) {
                return true;
            }
        }
        return false;
    }

    public Employee getEmployeeById(int id) {
        for (Employee employee : employees) {
            if (employee != null && employee.getId() == id) {
                return employee;
            }
        }
        return null;
    }
}

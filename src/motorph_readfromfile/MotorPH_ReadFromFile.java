package motorph_readfromfile;


import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.text.DecimalFormat;

public class MotorPH_ReadFromFile {


    public static void main(String[] args) {
        DecimalFormat df = new DecimalFormat("0.00");

// File location
String fileName = "src/motorph_readfromfile/employee_data.txt";

// Check if the file exists
File file = new File(fileName);

if (!file.exists()) {
    System.out.println("Error: employee_data.txt was not found.");
    System.out.println("Place employee_data.txt in the project folder.");
    return;
}

        int recordCount = 0;

        // BufferedReader reads the text file line by line efficiently.
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            boolean isFirstLine = true;

            // Read each line until the end of the file.
            while ((line = reader.readLine()) != null) {

                // Skip blank lines so they do not cause parsing errors.
                if (line.trim().isEmpty()) {
                    continue;
                }

                // Skip the header row because it contains column names, not employee data.
                if (isFirstLine) {
                    isFirstLine = false;
                    continue;
                }

                // The uploaded employee file is tab-separated, so split using \t.
                String[] data = line.split("\\t");

                // Validate that the row contains enough columns before accessing them.
                if (data.length < 19) {
                    System.out.println("Invalid record format: " + line);
                    System.out.println();
                    continue;
                }

                // Build the employee name using first name and last name columns.
                String lastName = data[1].trim();
                String firstName = data[2].trim();
                String employeeName = firstName + " " + lastName;

                // Gross Semi-monthly Rate is in column 18 (index 17) in your file.
                // Remove quotes and commas so it can be converted to a number.
                String grossSalaryText = data[17].trim().replace("\"", "").replace(",", "");

                double grossSalary;

                try {
                    // Convert the salary text into a numeric value.
                    grossSalary = Double.parseDouble(grossSalaryText);
                } catch (NumberFormatException e) {
                    System.out.println("Invalid salary format for employee: " + employeeName);
                    System.out.println();
                    continue;
                }

                // Validate that the salary is a positive value.
                if (grossSalary <= 0) {
                    System.out.println("Invalid salary value for employee: " + employeeName);
                    System.out.println();
                    continue;
                }

                // Compute each deduction using separate methods.
                double sss = calculateSSS(grossSalary);
                double philHealth = calculatePhilHealth(grossSalary);
                double pagIbig = calculatePagIbig(grossSalary);
                double incomeTax = calculateIncomeTax(grossSalary);

                // Compute total deductions and final net pay.
                double totalDeductions = sss + philHealth + pagIbig + incomeTax;
                double netPay = grossSalary - totalDeductions;

                // Display a clear payroll summary for the current employee.
                System.out.println("========== MotorPH Payroll Summary ==========");
                System.out.println("Employee Name : " + employeeName);
                System.out.println("Gross Salary  : " + df.format(grossSalary));
                System.out.println("SSS           : " + df.format(sss));
                System.out.println("PhilHealth    : " + df.format(philHealth));
                System.out.println("Pag-IBIG      : " + df.format(pagIbig));
                System.out.println("Income Tax    : " + df.format(incomeTax));
                System.out.println("Net Pay       : " + df.format(netPay));
                System.out.println();

                recordCount++;
            }

            System.out.println("Total records processed: " + recordCount);

        } catch (IOException e) {
            System.out.println("Error: Unable to read employee_data.txt");
        }
    }

    // Finds employee_data.txt in common locations.
    public static String findEmployeeFile() {
        String[] possiblePaths = {
            "employee_data.txt",
            "src/employee_data.txt",
            "src/totalworkhours/employee_data.txt"
        };

        for (String path : possiblePaths) {
            File file = new File(path);
            if (file.exists() && file.canRead()) {
                return path;
            }
        }

        return null;
    }

    // Computes SSS deduction.
    // This uses a simple percentage-based computation.
    public static double calculateSSS(double grossSalary) {
        return grossSalary * 0.045;
    }

    // Computes PhilHealth deduction.
    // This uses a simple percentage-based computation.
    public static double calculatePhilHealth(double grossSalary) {
        return grossSalary * 0.015;
    }

    // Computes Pag-IBIG deduction.
    // This uses a fixed value for simplicity.
    public static double calculatePagIbig(double grossSalary) {
        return 100.00;
    }

    // Computes income tax using bracket-based logic.
    public static double calculateIncomeTax(double grossSalary) {
        if (grossSalary <= 20833) {
            return 0.00;
        } else if (grossSalary <= 33332) {
            return (grossSalary - 20833) * 0.15;
        } else if (grossSalary <= 66666) {
            return 1875.00 + ((grossSalary - 33333) * 0.20);
        } else if (grossSalary <= 166666) {
            return 8541.80 + ((grossSalary - 66667) * 0.25);
        } else if (grossSalary <= 666666) {
            return 33541.80 + ((grossSalary - 166667) * 0.30);
        } else {
            return 183541.80 + ((grossSalary - 666667) * 0.35);
        }
    }
}
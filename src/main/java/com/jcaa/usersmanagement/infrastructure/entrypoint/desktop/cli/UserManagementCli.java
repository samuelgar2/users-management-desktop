
package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli;

import com.jcaa.usersmanagement.application.service.ReportNotificationService;
import com.jcaa.usersmanagement.application.service.ReportExportService;
import java.nio.file.Path;
import com.jcaa.usersmanagement.application.port.out.CeaQueryPort;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.CreatePersonaHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.CreateUserHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.DeletePersonaHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.DeleteUserHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.FindPersonaByIdHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.FindUserByIdHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.ListPersonasHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.ListUsersHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.LoginHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.OperationHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.UpdatePersonaHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler.UpdateUserHandler;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.PersonaResponsePrinter;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.UserResponsePrinter;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.menu.MenuOption;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.PersonaController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.UserController;
import jakarta.validation.ConstraintViolationException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class UserManagementCli {

  private static final String BANNER = """
            ==========================================
                 Users Management System
            ==========================================""";

  private static final String MENU_BORDER =
          "  ==========================================";

  private final UserController userController;
  private final PersonaController personaController;
  private final CeaQueryPort ceaQueryPort;
  private final ReportExportService reportExportService;
  private final ReportNotificationService reportNotificationService;
  private final ConsoleIO console;

  public void start() {
    console.println(BANNER);
    final UserResponsePrinter userPrinter = new UserResponsePrinter(console);
    final PersonaResponsePrinter personaPrinter = new PersonaResponsePrinter(console);
    runLoop(buildHandlers(userPrinter, personaPrinter));
  }

  private void runLoop(final Map<MenuOption, OperationHandler> handlers) {
    boolean running = true;

    while (running) {
      printMenu();
      final int choice = console.readInt("\n  Option: ");
      final Optional<MenuOption> option = MenuOption.fromNumber(choice);

      if (option.isEmpty()) {
        console.println("  Invalid option. Please try again.");
      } else if (option.get() == MenuOption.EXIT) {
        console.println("\n  Goodbye!\n");
        running = false;
      } else {
        executeHandler(handlers, option.get());
      }
    }
  }

  private void executeHandler(
          final Map<MenuOption, OperationHandler> handlers,
          final MenuOption option) {
    try {
      handlers.get(option).handle();
    } catch (final ConstraintViolationException exception) {
      console.println("  Validation errors:");
      exception.getConstraintViolations()
              .forEach(violation ->
                      console.println("    - " + violation.getMessage()));
    } catch (final RuntimeException exception) {
      console.println("  Unexpected error: " + exception.getMessage());
    }
  }

  private Map<MenuOption, OperationHandler> buildHandlers(
          final UserResponsePrinter userPrinter,
          final PersonaResponsePrinter personaPrinter) {

    return Map.ofEntries(
            // Operaciones de usuarios
            Map.entry(MenuOption.LIST_USERS,
                    new ListUsersHandler(userController, userPrinter)),
            Map.entry(MenuOption.FIND_USER,
                    new FindUserByIdHandler(userController, console, userPrinter)),
            Map.entry(MenuOption.CREATE_USER,
                    new CreateUserHandler(userController, console, userPrinter)),
            Map.entry(MenuOption.UPDATE_USER,
                    new UpdateUserHandler(userController, console, userPrinter)),
            Map.entry(MenuOption.DELETE_USER,
                    new DeleteUserHandler(userController, console)),
            Map.entry(MenuOption.LOGIN,
                    new LoginHandler(userController, console, userPrinter)),

            // Operaciones de personas
            Map.entry(MenuOption.CREATE_PERSONA,
                    new CreatePersonaHandler(personaController, console, personaPrinter)),
            Map.entry(MenuOption.FIND_PERSONA,
                    new FindPersonaByIdHandler(personaController, console, personaPrinter)),
            Map.entry(MenuOption.LIST_PERSONAS,
                    new ListPersonasHandler(personaController, console, personaPrinter)),
            Map.entry(MenuOption.UPDATE_PERSONA,
                    new UpdatePersonaHandler(personaController, console, personaPrinter)),
            Map.entry(MenuOption.DELETE_PERSONA,
                    new DeletePersonaHandler(personaController, console)),

            // Consultas del CEA
            Map.entry(MenuOption.CEA_PERSONS_BY_SEX_AND_AGE, () -> {
              final String sex = console.readRequired("  Sex: ");
              final int minimumAge = console.readInt("  Minimum age: ");
              final int maximumAge = console.readInt("  Maximum age: ");

              executeCeaQuery(
                      "Personas por sexo y rango de edad",
                      () -> ceaQueryPort.findPersonsBySexAndAgeRange(
                              sex, minimumAge, maximumAge));
            }),

            Map.entry(MenuOption.CEA_PERSONS_BY_BIRTHPLACE,
                    () -> executeCeaQuery(
                            "Personas con municipio y provincia de nacimiento",
                            ceaQueryPort::findPersonsWithBirthplace)),

            Map.entry(MenuOption.CEA_PERSONS_BY_MUNICIPALITY,
                    () -> executeCeaQuery(
                            "Cantidad de personas por municipio",
                            ceaQueryPort::countPersonsByMunicipality)),

            Map.entry(MenuOption.CEA_FAMILY_RELATIONSHIPS,
                    () -> executeCeaQuery(
                            "Relaciones familiares",
                            ceaQueryPort::findFamilyRelationships)),

            Map.entry(MenuOption.CEA_ADDRESS_HISTORY, () -> {
              final int personId = console.readInt("  Person ID: ");

              executeCeaQuery(
                      "Historial de direcciones por persona",
                      () -> ceaQueryPort.findAddressHistoryByPersonId(personId));
            })
    );
  }


  private void executeCeaQuery(
          final String queryName,
          final CeaQueryAction action) {

    try {
      console.println("\n  Executing CEA query...");
      final List<Map<String, Object>> rows = action.execute();

      if (rows == null || rows.isEmpty()) {
        console.println("  No records found.");
      } else {
        console.println("\n  Query results:");
        console.println("  ------------------------------------------");

        for (final Map<String, Object> row : rows) {
          console.println("  " + row);
        }

        console.println("  ------------------------------------------");
        console.printf("  Total records: %d%n", rows.size());
      }

      exportQueryResults(queryName, rows);

    } catch (final Exception exception) {
      console.println("  CEA database query failed: "
              + exception.getMessage());
    }

  }

private void exportQueryResults(
        final String queryName,
        final List<Map<String, Object>> rows) {

  console.println("\n  Export report:");
  console.println("  [1] JSON");
  console.println("  [2] Excel");
  console.println("  [3] PDF");
  console.println("  [0] Do not export");

  final int option = console.readInt("  Select format: ");

  if (option == 0) {
    console.println("  Export cancelled.");
    return;
  }

  final String format = switch (option) {
    case 1 -> "json";
    case 2 -> "excel";
    case 3 -> "pdf";
    default -> null;
  };

  if (format == null) {
    console.println("  Invalid export option.");
    return;
  }

  try {
    final Path file = reportExportService.export(rows, format);

    console.println("  Report exported successfully: "
            + file.toAbsolutePath());

    try {
      reportNotificationService.notifyReportGenerated(
              queryName,
              format.toUpperCase(),
              rows.size(),
              file.toAbsolutePath().toString());

      console.println("  Email notification sent successfully.");

    } catch (final Exception emailException) {
      console.println("  Report was exported, but email notification failed: "
              + emailException.getMessage());
    }

  } catch (final Exception exception) {
    console.println("  Report export failed: "
            + exception.getMessage());
  }

  }


  private void printMenu() {
    console.println();
    console.println(MENU_BORDER);
    console.println("    Main Menu");
    console.println(MENU_BORDER);

    for (final MenuOption option : MenuOption.values()) {
      console.printf("    [%d] %s%n",
              option.getNumber(), option.getDescription());
    }

    console.println(MENU_BORDER);
  }

  @FunctionalInterface
  private interface CeaQueryAction {
    List<Map<String, Object>> execute() throws Exception;
  }
}

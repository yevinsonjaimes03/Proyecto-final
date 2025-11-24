import java.util.*;

public class SENA {

    // ==================== SINGLETON ====================
    private static class GestorUsuarios {
        // La única instancia (lazy initialization + thread-safe)
        private static final GestorUsuarios INSTANCIA = new GestorUsuarios();

        // Base de datos en memoria
        private final Map<String, Aspirante> usuarios = new HashMap<>();

        // Constructor privado → nadie puede hacer new GestorUsuarios()
        private GestorUsuarios() {
            // Puedes inicializar datos de prueba aquí si quieres
        }

        // Método público para obtener la única instancia
        public static GestorUsuarios obtenerInstancia() {
            return INSTANCIA;
        }

        // Métodos delegados para encapsular el acceso al mapa
        public Aspirante obtener(String nombre) {
            return usuarios.get(nombre);
        }

        public void agregar(String nombre, Aspirante aspirante) {
            usuarios.put(nombre, aspirante);
        }

        public boolean contiene(String nombre) {
            return usuarios.containsKey(nombre);
        }

        public void eliminar(String nombre) {
            usuarios.remove(nombre);
        }

        public Collection<Aspirante> obtenerTodosAspirantes() {
            return usuarios.values();
        }

        public Set<Map.Entry<String, Aspirante>> obtenerEntradas() {
            return usuarios.entrySet();
        }
    }
    // ==================================================

    private static final Scanner scanner = new Scanner(System.in).useLocale(Locale.US);

    // Clase interna para representar a un aspirante
    static class Aspirante {
        String rol = "aspirante";
        String contraseña;
        String historialLaboral;
        String historialAcademico;
        String contacto;

        public Aspirante(String contraseña, String historialLaboral,
                         String historialAcademico, String contacto) {
            this.contraseña = contraseña;
            this.historialLaboral = historialLaboral;
            this.historialAcademico = historialAcademico;
            this.contacto = contacto;
        }
    }

    public static void main(String[] args) {
        System.out.println("¡Bienvenidos a la plataforma de la Agencia Pública de Empleo SENA!\n");
        menuPrincipal();
    }

    private static void menuPrincipal() {
        while (true) {
            System.out.println("\n" + "=".repeat(50));
            System.out.println("   AGENCIA PÚBLICA DE EMPLEO - SENA");
            System.out.println("=".repeat(50));
            System.out.println("1. Ingresar como Aspirante");
            System.out.println("2. Ingresar como Empleador");
            System.out.println("3. Salir");
            System.out.print("\nSeleccione una opción (1-3): ");

            String opcion = scanner.nextLine().trim();

            switch (opcion) {
                case "1" -> menuAspirante();
                case "2" -> menuEmpleador();
                case "3" -> {
                    System.out.println("\n¡Gracias por usar la plataforma del SENA! Éxitos en tu búsqueda laboral.");
                    return;
                }
                default -> System.out.println("Opción no válida. Por favor, elige 1, 2 o 3.");
            }
        }
    }

    private static void menuAspirante() {
        System.out.print("\nIngrese su nombre de usuario: ");
        String nombre = scanner.nextLine().trim();

        GestorUsuarios db = GestorUsuarios.obtenerInstancia();

        if (!db.contiene(nombre)) {
            System.out.println("Usuario no encontrado. Procedamos a registrarte.");
            registrarAspirante(nombre);
            return;
        }

        Aspirante aspirante = db.obtener(nombre);
        int intentos = 3;

        while (intentos > 0) {
            System.out.print("Ingrese su contraseña: ");
            String contraseña = scanner.nextLine();

            if (aspirante.contraseña.equals(contraseña)) {
                System.out.printf("\n¡Bienvenido de nuevo, %s!\n", nombre);
                submenuAspirante(nombre);
                return;
            } else {
                intentos--;
                System.out.printf("Contraseña incorrecta. Te quedan %d intento(s).\n", intentos);
            }
        }
        System.out.println("Demasiados intentos fallidos. Volviendo al menú principal.");
    }

    private static void registrarAspirante(String nombre) {
        GestorUsuarios db = GestorUsuarios.obtenerInstancia();

        if (db.contiene(nombre)) {
            System.out.println("Este nombre de usuario ya está registrado.");
            return;
        }

        System.out.print("Cree una contraseña segura: ");
        String contraseña = scanner.nextLine();

        if (contraseña.length() < 4) {
            System.out.println("La contraseña debe tener al menos 4 caracteres.");
            return;
        }

        System.out.print("Ingrese su historial laboral (experiencia previa): ");
        String historialLaboral = scanner.nextLine();

        System.out.print("Ingrese su historial académico (estudios, certificados): ");
        String historialAcademico = scanner.nextLine();

        System.out.print("Ingrese su información de contacto (teléfono, correo, ciudad): ");
        String contacto = scanner.nextLine();

        db.agregar(nombre, new Aspirante(contraseña, historialLaboral, historialAcademico, contacto));
        System.out.printf("¡Registro exitoso, %s! Bienvenido a la plataforma.\n", nombre);
    }

    private static void submenuAspirante(String nombre) {
        GestorUsuarios db = GestorUsuarios.obtenerInstancia();

        while (true) {
            System.out.println("\n--- Menú Aspirante ---");
            System.out.println("1. Actualizar mi información");
            System.out.println("2. Eliminar mi cuenta");
            System.out.println("3. Cerrar sesión");
            System.out.print("Elige una opción: ");

            String op = scanner.nextLine().trim();

            switch (op) {
                case "1" -> actualizarAspirante(nombre);
                case "2" -> {
                    if (confirmarEliminacion(nombre)) return;
                }
                case "3" -> {
                    System.out.println("Sesión cerrada.");
                    return;
                }
                default -> System.out.println("Opción inválida.");
            }
        }
    }

    private static void actualizarAspirante(String nombre) {
        GestorUsuarios db = GestorUsuarios.obtenerInstancia();
        Aspirante a = db.obtener(nombre);

        System.out.println("\n--- Actualización de Datos --- (deja en blanco para no cambiar)");

        System.out.printf("Historial laboral actual [%s]: ", a.historialLaboral);
        String nuevoLaboral = scanner.nextLine();
        if (!nuevoLaboral.isBlank()) a.historialLaboral = nuevoLaboral;

        System.out.printf("Historial académico actual [%s]: ", a.historialAcademico);
        String nuevoAcademico = scanner.nextLine();
        if (!nuevoAcademico.isBlank()) a.historialAcademico = nuevoAcademico;

        System.out.printf("Contacto actual [%s]: ", a.contacto);
        String nuevoContacto = scanner.nextLine();
        if (!nuevoContacto.isBlank()) a.contacto = nuevoContacto;

        System.out.print("Nueva contraseña (deja vacío para no cambiar): ");
        String nuevaContra = scanner.nextLine();
        if (!nuevaContra.isBlank()) a.contraseña = nuevaContra;

        System.out.println("¡Datos actualizados exitosamente!");
    }

    private static boolean confirmarEliminacion(String nombre) {
        System.out.printf("¿Estás SEGURO de eliminar permanentemente la cuenta '%s'? (sí/no): ", nombre);
        String confirm = scanner.nextLine().trim().toLowerCase();
        if (confirm.equals("sí") || confirm.equals("si") || confirm.equals("s") || confirm.equals("yes")) {
            GestorUsuarios.obtenerInstancia().eliminar(nombre);
            System.out.println("Cuenta eliminada exitosamente. ¡Lamentamos verte partir!");
            return true;
        } else {
            System.out.println("Operación cancelada. Tu cuenta está segura.");
            return false;
        }
    }

    private static void menuEmpleador() {
        System.out.println("\n¡Bienvenido, empleador! Aquí puedes buscar talento.");
        while (true) {
            System.out.println("\n--- Menú Empleador ---");
            System.out.println("1. Ver todos los aspirantes");
            System.out.println("2. Buscar por palabra clave");
            System.out.println("3. Volver al menú principal");
            System.out.print("Elige una opción: ");

            String op = scanner.nextLine().trim();

            switch (op) {
                case "1" -> mostrarAspirantes();
                case "2" -> filtrarPorPalabraClave();
                case "3" -> { return; }
                default -> System.out.println("Opción inválida.");
            }
        }
    }

    private static void mostrarAspirantes() {
        GestorUsuarios db = GestorUsuarios.obtenerInstancia();

        List<String> aspirantes = db.obtenerEntradas().stream()
                .filter(e -> e.getValue().rol.equals("aspirante"))
                .map(Map.Entry::getKey)
                .sorted()
                .toList();

        if (aspirantes.isEmpty()) {
            System.out.println("No hay aspirantes registrados en este momento.");
            return;
        }

        System.out.printf("\nHay %d aspirante(s) registrado(s):\n", aspirantes.size());
        for (int i = 0; i < aspirantes.size(); i++) {
            System.out.printf("   %d. %s\n", i + 1, aspirantes.get(i));
        }

        System.out.print("\nEscribe el número del aspirante para ver su hoja de vida (o Enter para volver): ");
        String seleccion = scanner.nextLine().trim();

        if (seleccion.isEmpty()) return;

        if (!seleccion.matches("\\d+")) {
            System.out.println("Entrada inválida.");
            return;
        }

        int index = Integer.parseInt(seleccion) - 1;
        if (index >= 0 && index < aspirantes.size()) {
            String nombre = aspirantes.get(index);
            Aspirante a = db.obtener(nombre);

            System.out.printf("\nHOJA DE VIDA - %s\n", nombre.toUpperCase());
            System.out.println("-".repeat(50));
            System.out.println("Contacto       : " + a.contacto);
            System.out.println("Formación      : " + a.historialAcademico);
            System.out.println("Experiencia    : " + a.historialLaboral);
            System.out.println("-".repeat(50));
        } else {
            System.out.println("Número fuera de rango.");
        }
    }

    private static void filtrarPorPalabraClave() {
        System.out.print("\nPalabra clave (ej: ingeniero, técnico, Excel, Bogotá): ");
        String palabra = scanner.nextLine().trim().toLowerCase();

        if (palabra.isEmpty()) {
            System.out.println("Debes ingresar una palabra clave.");
            return;
        }

        GestorUsuarios db = GestorUsuarios.obtenerInstancia();

        List<Map.Entry<String, Aspirante>> encontrados = db.obtenerEntradas().stream()
                .filter(e -> e.getValue().rol.equals("aspirante"))
                .filter(e -> (e.getValue().historialLaboral.toLowerCase().contains(palabra) ||
                              e.getValue().historialAcademico.toLowerCase().contains(palabra)))
                .sorted(Map.Entry.comparingByKey())
                .toList();

        if (encontrados.isEmpty()) {
            System.out.printf("No se encontraron aspirantes con la palabra '%s'.\n", palabra);
        } else {
            System.out.printf("\nSe encontraron %d aspirante(s) con '%s':\n\n", encontrados.size(), palabra);
            for (var entry : encontrados) {
                String nombre = entry.getKey();
                Aspirante a = entry.getValue();
                System.out.printf("→ %s\n", nombre);
                System.out.printf("   Estudios: %s\n", a.historialAcademico);
                System.out.printf("   Experiencia: %s\n", a.historialLaboral);
                System.out.printf("   Contacto: %s\n\n", a.contacto);
            }
        }
    }
}
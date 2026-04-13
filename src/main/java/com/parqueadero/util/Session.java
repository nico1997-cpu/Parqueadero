package com.parqueadero.util;

import com.parqueadero.model.Usuario;

/**
 * Sesión global del usuario autenticado (Singleton de sesión).
 */
public class Session {
    private static Usuario usuarioActual;

    public static void iniciar(Usuario u) { usuarioActual = u; }
    public static void cerrar()           { usuarioActual = null; }
    public static Usuario getUsuario()    { return usuarioActual; }

    public static boolean esAdmin() {
        return usuarioActual != null && "ADMINISTRADOR".equals(usuarioActual.getRol());
    }
}

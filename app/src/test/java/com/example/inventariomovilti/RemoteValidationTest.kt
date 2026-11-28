package com.example.inventariomovilti

import com.example.inventariomovilti.remote.RemoteViewModel
import org.junit.Assert.*
import org.junit.Test

class RemoteValidationTest {
    @Test fun productoValido() {
        RemoteViewModel.validar("Audífonos", "Tecnología", 15, 5)
    }
    @Test fun stockNegativoSeRechaza() {
        assertThrows(IllegalArgumentException::class.java) {
            RemoteViewModel.validar("Audífonos", "Tecnología", -1, 5)
        }
    }
    @Test fun nombreVacioSeRechaza() {
        assertThrows(IllegalArgumentException::class.java) {
            RemoteViewModel.validar(" ", "Tecnología", 1, 0)
        }
    }
}

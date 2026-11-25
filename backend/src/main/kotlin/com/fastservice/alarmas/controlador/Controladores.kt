package com.fastservice.alarmas.controlador

import com.fasterxml.jackson.databind.JsonNode
import com.fastservice.alarmas.dto.AlertaEntrada
import com.fastservice.alarmas.dto.AlertaRespuesta
import com.fastservice.alarmas.dto.CambioEstado
import com.fastservice.alarmas.dto.ErrorRespuesta
import com.fastservice.alarmas.dto.EstadoServidor
import com.fastservice.alarmas.dto.EventoRespuesta
import com.fastservice.alarmas.servicio.AlertaService
import com.fastservice.alarmas.servicio.DatoInvalido
import com.fastservice.alarmas.servicio.EstadoService
import com.fastservice.alarmas.servicio.EventoService
import com.fastservice.alarmas.servicio.RecursoNoEncontrado
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.CrossOrigin
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestController
@CrossOrigin
@RequestMapping("/api/alertas")
class AlertaController(private val servicio: AlertaService) {

    @GetMapping
    fun listar(): List<AlertaRespuesta> = servicio.listar()

    @GetMapping("/{id}")
    fun obtener(@PathVariable id: Long): AlertaRespuesta = servicio.obtener(id)

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun crear(@Valid @RequestBody entrada: AlertaEntrada): AlertaRespuesta = servicio.crear(entrada)

    @PutMapping("/{id}/estado")
    fun cambiarEstado(@PathVariable id: Long, @Valid @RequestBody cuerpo: CambioEstado): AlertaRespuesta =
        servicio.cambiarEstado(id, cuerpo.estado)

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun eliminar(@PathVariable id: Long) = servicio.eliminar(id)

    @GetMapping("/{id}/foto")
    fun foto(@PathVariable id: Long): ResponseEntity<ByteArray> =
        ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).body(servicio.foto(id))
}

/** Endpoint genérico: recibe cualquier dato JSON (bitácora en tiempo real). */
@RestController
@CrossOrigin
@RequestMapping("/api/eventos")
class EventoController(private val servicio: EventoService) {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun registrar(@RequestBody cuerpo: JsonNode): EventoRespuesta = servicio.registrar(cuerpo)

    @GetMapping
    fun ultimos(@RequestParam(defaultValue = "50") limite: Int): List<EventoRespuesta> = servicio.ultimos(limite)
}

/** Salud del servidor: lo usa el panel y sirve para probar la conexión desde el navegador. */
@RestController
@CrossOrigin
class EstadoController(private val servicio: EstadoService) {
    @GetMapping("/api/estado")
    fun estado(): EstadoServidor = servicio.estado()
}

/** Convierte las excepciones en respuestas JSON con el código HTTP correcto. */
@RestControllerAdvice
class ManejadorErrores {

    @ExceptionHandler(RecursoNoEncontrado::class)
    fun noEncontrado(e: RecursoNoEncontrado) =
        ResponseEntity.status(HttpStatus.NOT_FOUND).contentType(MediaType.APPLICATION_JSON).body(ErrorRespuesta(404, e.mensaje))

    @ExceptionHandler(DatoInvalido::class)
    fun invalido(e: DatoInvalido) =
        ResponseEntity.badRequest().contentType(MediaType.APPLICATION_JSON).body(ErrorRespuesta(400, e.mensaje))

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun validacion(e: MethodArgumentNotValidException) =
        ResponseEntity.badRequest().contentType(MediaType.APPLICATION_JSON).body(
            ErrorRespuesta(400, "Validación fallida", e.bindingResult.fieldErrors.map { "${it.field}: ${it.defaultMessage}" })
        )

    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun jsonMalformado(e: HttpMessageNotReadableException) =
        ResponseEntity.badRequest().contentType(MediaType.APPLICATION_JSON).body(ErrorRespuesta(400, "JSON inválido o vacío"))
}

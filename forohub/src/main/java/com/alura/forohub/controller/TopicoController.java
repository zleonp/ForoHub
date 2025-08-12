    package com.alura.forohub.controller;

    import com.alura.forohub.modelo.Topico;
    import com.alura.forohub.modelo.TopicoRepository;
    import com.alura.forohub.dto.TopicoRequest;
    import com.alura.forohub.dto.TopicoResponse;
    import jakarta.validation.Valid;
    import org.springframework.data.domain.Page;
    import org.springframework.data.domain.Pageable;
    import org.springframework.data.web.PageableDefault;
    import org.springframework.http.ResponseEntity;
    import org.springframework.transaction.annotation.Transactional;
    import org.springframework.web.bind.annotation.*;

    import java.util.List;
    import java.util.Optional;

    @RestController
    @RequestMapping("/topicos")
    public class TopicoController {

        private final TopicoRepository repository;

        public TopicoController(TopicoRepository repository) {
            this.repository = repository;
        }

        @PostMapping
        @Transactional
        public ResponseEntity<?> registrar(@RequestBody @Valid TopicoRequest datos) {
            if (repository.existsByTituloAndMensaje(datos.getTitulo(), datos.getMensaje())) {
                return ResponseEntity.badRequest().body("Ya existe un tópico con ese título y mensaje.");
            }

            Topico topico = new Topico(
                    datos.getTitulo(),
                    datos.getMensaje(),
                    datos.getAutor(),
                    datos.getCurso()
            );

            repository.save(topico);
            return ResponseEntity.ok("Tópico creado exitosamente.");
        }

        @GetMapping("/{id}")
        public ResponseEntity<?> obtenerDetalle(@PathVariable Long id) {
            Optional<TopicoResponse> optionalTopico = repository.findById(id)
                    .map(topico -> new TopicoResponse(
                            topico.getTitulo(),
                            topico.getMensaje(),
                            topico.getFechaCreacion(),
                            topico.getStatus(),
                            topico.getAutor(),
                            topico.getCurso()
                    ));

            if (optionalTopico.isPresent()) {
                return ResponseEntity.ok(optionalTopico.get());
            } else {
                return ResponseEntity.status(404).body("Tópico no encontrado con ID: " + id);
            }
        }



        @GetMapping
        public List<TopicoResponse> listarTodos() {
            return repository.findAll().stream()
                    .map(topico -> new TopicoResponse(
                            topico.getTitulo(),
                            topico.getMensaje(),
                            topico.getFechaCreacion(),
                            topico.getStatus(),
                            topico.getAutor(),
                            topico.getCurso()
                    ))
                    .toList();
        }

        @GetMapping("/ordenado")
        public Page<TopicoResponse> listarOrdenado(
                @PageableDefault(size = 10, sort = "fechaCreacion") Pageable pageable) {

            return repository.findAll(pageable)
                    .map(topico -> new TopicoResponse(
                            topico.getTitulo(),
                            topico.getMensaje(),
                            topico.getFechaCreacion(),
                            topico.getStatus(),
                            topico.getAutor(),
                            topico.getCurso()
                    ));
        }

        @GetMapping("/buscar")
        public Page<TopicoResponse> buscarPorCurso(
                @RequestParam String curso,
                @PageableDefault(size = 10, sort = "fechaCreacion") Pageable pageable) {

            return repository.findAllByCursoContainingIgnoreCase(curso, pageable)
                    .map(topico -> new TopicoResponse(
                            topico.getTitulo(),
                            topico.getMensaje(),
                            topico.getFechaCreacion(),
                            topico.getStatus(),
                            topico.getAutor(),
                            topico.getCurso()
                    ));
        }

        @GetMapping("/anio")
        public Page<TopicoResponse> buscarPorAnio(
                @RequestParam int anio,
                @PageableDefault(size = 10, sort = "fechaCreacion") Pageable pageable) {

            return repository.buscarPorAnio(anio, pageable)
                    .map(topico -> new TopicoResponse(
                            topico.getTitulo(),
                            topico.getMensaje(),
                            topico.getFechaCreacion(),
                            topico.getStatus(),
                            topico.getAutor(),
                            topico.getCurso()
                    ));
        }
        @PutMapping("/{id}")
        @Transactional
        public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody @Valid TopicoRequest datos) {
            var optionalTopico = repository.findById(id);

            if (optionalTopico.isEmpty()) {
                return ResponseEntity.status(404).body("No se encontró el tópico con ID: " + id);
            }

            // Verificar duplicados
            boolean existeDuplicado = repository.existsByTituloAndMensaje(datos.getTitulo(), datos.getMensaje());
            Topico topicoExistente = optionalTopico.get();

            if (existeDuplicado
                    && (!topicoExistente.getTitulo().equals(datos.getTitulo())
                    || !topicoExistente.getMensaje().equals(datos.getMensaje()))) {
                return ResponseEntity.badRequest().body("Ya existe un tópico con ese título y mensaje.");
            }

            // Actualizar campos
            topicoExistente.setTitulo(datos.getTitulo());
            topicoExistente.setMensaje(datos.getMensaje());
            topicoExistente.setAutor(datos.getAutor());
            topicoExistente.setCurso(datos.getCurso());

            repository.save(topicoExistente);

            TopicoResponse response = new TopicoResponse(
                    topicoExistente.getTitulo(),
                    topicoExistente.getMensaje(),
                    topicoExistente.getFechaCreacion(),
                    topicoExistente.getStatus(),
                    topicoExistente.getAutor(),
                    topicoExistente.getCurso()
            );

            return ResponseEntity.ok(response);
        }
        @DeleteMapping("/{id}")
        @Transactional
        public ResponseEntity<?> eliminar(@PathVariable Long id) {
            if (!repository.existsById(id)) {
                return ResponseEntity.status(404).body("No se encontró el tópico con ID: " + id);
            }

            repository.deleteById(id);
            return ResponseEntity.noContent().build(); // 204 No Content, común en borrados exitosos
        }


    }

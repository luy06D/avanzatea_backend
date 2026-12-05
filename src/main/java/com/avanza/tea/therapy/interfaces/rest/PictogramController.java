package com.avanza.tea.therapy.interfaces.rest;

import com.avanza.tea.therapy.application.CatalogService;
import com.avanza.tea.therapy.application.CatalogService.PictogramRequest;
import com.avanza.tea.therapy.application.CatalogService.PictogramView;
import com.avanza.tea.therapy.domain.model.enums.CategoryPictograma;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/pictograms")
public class PictogramController {
    private final CatalogService service;

    @Value("${avanza.pictograms.directory:uploads/pictograms}")
    private Path imageDirectory;

    @GetMapping
    public List<PictogramView> list(@RequestParam(required = false) CategoryPictograma category,
                                    @RequestParam(required = false) String search) {
        return service.pictograms(category, search);
    }

    @GetMapping("/{id}")
    public PictogramView find(@PathVariable Long id) {
        return service.pictogram(id);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public PictogramView create(@RequestBody PictogramRequest request) {
        return service.savePictogram(null, request);
    }

    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public PictogramView update(@PathVariable Long id, @RequestBody PictogramRequest request) {
        return service.savePictogram(id, request);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public PictogramView createWithImage(@RequestParam String name, @RequestParam CategoryPictograma category,
                                         @RequestParam MultipartFile image) throws IOException {
        return saveWithImage(null, name, category, image);
    }

    @PutMapping(path = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public PictogramView updateWithImage(@PathVariable Long id, @RequestParam String name,
                                         @RequestParam CategoryPictograma category,
                                         @RequestParam MultipartFile image) throws IOException {
        return saveWithImage(id, name, category, image);
    }

    @GetMapping(path = "/images/{id}.png", produces = MediaType.IMAGE_PNG_VALUE)
    public FileSystemResource image(@PathVariable UUID id) {
        Path path = imageDirectory.resolve(id + ".png");
        if (!Files.isRegularFile(path)) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return new FileSystemResource(path);
    }

    private PictogramView saveWithImage(Long id, String name, CategoryPictograma category,
                                        MultipartFile image) throws IOException {
        validatePng(image);
        String filename = UUID.randomUUID() + ".png";
        Path path = Files.createDirectories(imageDirectory).resolve(filename);
        try {
            image.transferTo(path);
            return service.savePictogram(id, new PictogramRequest(name, category, "/api/pictograms/images/" + filename));
        } catch (IOException | RuntimeException error) {
            try {
                Files.deleteIfExists(path);
            } catch (IOException cleanupError) {
                error.addSuppressed(cleanupError);
            }
            throw error;
        }
    }

    private void validatePng(MultipartFile image) {
        if (image.isEmpty() || image.getSize() > 1024 * 1024) {
            throw new IllegalArgumentException("Selecciona un archivo PNG de hasta 1 MB.");
        }
        try (var stream = new MemoryCacheImageInputStream(image.getInputStream())) {
            var readers = ImageIO.getImageReaders(stream);
            if (readers.hasNext()) {
                var reader = readers.next();
                try {
                    reader.setInput(stream);
                    if ("png".equalsIgnoreCase(reader.getFormatName())
                            && reader.getWidth(0) <= 4096 && reader.getHeight(0) <= 4096
                            && reader.read(0) != null) return;
                } finally {
                    reader.dispose();
                }
            }
        } catch (IOException error) {
            throw new IllegalArgumentException("El archivo PNG no se pudo leer.", error);
        }
        throw new IllegalArgumentException("Selecciona un PNG válido de hasta 4096 × 4096 píxeles.");
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.deletePictogram(id);
    }
}

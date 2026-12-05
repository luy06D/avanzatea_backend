package com.avanza.tea;

import com.avanza.tea.therapy.application.CatalogService;
import com.avanza.tea.therapy.application.CatalogService.PictogramRequest;
import com.avanza.tea.therapy.application.CatalogService.PictogramView;
import com.avanza.tea.therapy.interfaces.rest.PictogramController;
import com.avanza.tea.therapy.interfaces.rest.TherapyExceptionHandler;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.file.Path;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class PictogramUploadTests {
    @TempDir Path imageDirectory;

    @Test
    void storesAndServesPngWhileRejectingInvalidContent() throws Exception {
        var service = new CatalogService(null, null) {
            @Override
            public PictogramView savePictogram(Long id, PictogramRequest request) {
                return new PictogramView(id == null ? 1L : id, request.name(), request.category(), request.imgUrl());
            }
        };
        var controller = new PictogramController(service);
        ReflectionTestUtils.setField(controller, "imageDirectory", imageDirectory);
        var mvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new TherapyExceptionHandler()).build();
        var bytes = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB), "png", bytes);
        byte[] png = bytes.toByteArray();

        var saved = mvc.perform(multipart("/api/pictograms")
                        .file(new MockMultipartFile("image", "saludo.png", "image/png", png))
                        .param("name", "Saludo").param("category", "ACCION"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Saludo"))
                .andReturn();
        String url = com.jayway.jsonpath.JsonPath.read(saved.getResponse().getContentAsString(), "$.imgUrl");

        mvc.perform(get(url)).andExpect(status().isOk())
                .andExpect(content().contentType("image/png")).andExpect(content().bytes(png));
        mvc.perform(multipart("/api/pictograms")
                        .file(new MockMultipartFile("image", "falso.png", "image/png", new byte[]{1, 2, 3}))
                        .param("name", "Saludo").param("category", "ACCION"))
                .andExpect(status().isBadRequest());
    }
}

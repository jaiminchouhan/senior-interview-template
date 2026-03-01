package com.elemental.tech.workitems.api;

import com.elemental.tech.workitems.api.dto.CreateWorkItemRequest;
import com.elemental.tech.workitems.api.dto.UpdateWorkItemStatusRequest;
import com.elemental.tech.workitems.api.dto.WorkItemResponse;
import com.elemental.tech.workitems.domain.WorkItem;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class WorkItemControllerIT {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper objectMapper;

    @Test
    void shouldCreateNewWorkItem() throws Exception {
        //Given
        final var req = new CreateWorkItemRequest(
                "Hello",
                "World",
                CreateWorkItemRequest.Priority.MEDIUM);

        //When
        final var response = mvc.perform(post("/api/work-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        //Then
        assert response.contains("Hello");
    }

    @Test
    void shouldListWorkItems() throws Exception {

        final var request =
                new CreateWorkItemRequest("Task A", "Desc",
                        CreateWorkItemRequest.Priority.HIGH);

        mvc.perform(post("/api/work-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        mvc.perform(get("/api/work-items"))
                .andExpect(status().isOk());
    }

    @Test
    void shouldGetWorkItemById() throws Exception {

        final var request =
                new CreateWorkItemRequest("Task X", "Desc",
                        CreateWorkItemRequest.Priority.LOW);

        final var response = mvc.perform(post("/api/work-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andReturn()
                .getResponse()
                .getContentAsString();

        final var created =
                objectMapper.readValue(response, WorkItemResponse.class);

        mvc.perform(get("/api/work-items/" + created.id()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Task X"));
    }

    @Test
    void shouldRejectInvalidStatusTransition() throws Exception {

        final var request =
                new CreateWorkItemRequest("Task Y", "Desc",
                        CreateWorkItemRequest.Priority.MEDIUM);

        final var response = mvc.perform(post("/api/work-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andReturn()
                .getResponse()
                .getContentAsString();

        final var created =
                objectMapper.readValue(response, WorkItemResponse.class);

        final var invalid =
                new UpdateWorkItemStatusRequest(
                        WorkItem.Status.DONE, 2L
                );

        mvc.perform(patch("/api/work-items/" + created.id() + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());
    }
}
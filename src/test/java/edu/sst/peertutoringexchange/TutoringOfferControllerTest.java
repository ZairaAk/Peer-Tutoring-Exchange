package edu.sst.peertutoringexchange;

import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import edu.sst.peertutoringexchange.repository.TutoringOfferRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.Set;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class TutoringOfferControllerTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private TutorProfileRepository tutorProfileRepository;

    @Autowired
    private TutoringOfferRepository tutoringOfferRepository;

    private MockMvc mockMvc;
    private Long ownerId;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        tutoringOfferRepository.deleteAll();
        tutorProfileRepository.deleteAll();

        TutorProfile owner = tutorProfileRepository.save(new TutorProfile(
                "Asha Rao",
                "asha@example.test",
                "I teach Java to beginners",
                Set.of("java")
        ));
        ownerId = owner.getId();
    }

    @Test
    void createListGetSearchAndFindByOwner() throws Exception {
        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Java collections practice",
                                  "description": "Beginner exercises on lists and maps",
                                  "topicTags": ["Collections", "java"],
                                  "ownerId": %d
                                }
                                """.formatted(ownerId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.ownerId").value(ownerId))
                .andExpect(jsonPath("$.topicTags", containsInAnyOrder("collections", "java")));

        mockMvc.perform(get("/api/listings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        Long id = tutoringOfferRepository.findAll().get(0).getId();

        mockMvc.perform(get("/api/listings/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Java collections practice"));

        mockMvc.perform(get("/api/listings/search").param("tag", "COLLECTIONS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/listings/search").param("tag", "python"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", ownerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void replaceAndPatchListing() throws Exception {
        Long id = createListingAndReturnId();

        mockMvc.perform(put("/api/listings/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Java streams practice",
                                  "description": "Beginner exercises on streams",
                                  "topicTags": ["streams", "java"],
                                  "ownerId": %d
                                }
                                """.formatted(ownerId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Java streams practice"))
                .andExpect(jsonPath("$.topicTags", containsInAnyOrder("streams", "java")));

        mockMvc.perform(patch("/api/listings/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": null,
                                  "description": "Patched description"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Java streams practice"))
                .andExpect(jsonPath("$.description").value("Patched description"))
                .andExpect(jsonPath("$.ownerId").value(ownerId));
    }

    @Test
    void unknownOwnerAndMissingListingReturnNotFound() throws Exception {
        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Java collections practice",
                                  "description": "Beginner exercises on lists and maps",
                                  "topicTags": ["collections"],
                                  "ownerId": 999999
                                }
                                """))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", 999999))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/listings/{id}", 999999))
                .andExpect(status().isNotFound());
    }

    @Test
    void invalidListingReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "",
                                  "description": "Invalid title",
                                  "topicTags": ["java"],
                                  "ownerId": %d
                                }
                                """.formatted(ownerId)))
                .andExpect(status().isBadRequest());
    }

    private Long createListingAndReturnId() throws Exception {
        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Java collections practice",
                                  "description": "Beginner exercises on lists and maps",
                                  "topicTags": ["collections"],
                                  "ownerId": %d
                                }
                                """.formatted(ownerId)))
                .andExpect(status().isCreated());

        return tutoringOfferRepository.findAll().get(0).getId();
    }
}
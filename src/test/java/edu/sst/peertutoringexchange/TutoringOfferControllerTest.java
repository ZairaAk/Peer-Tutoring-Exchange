package edu.sst.peertutoringexchange;

import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.entity.TutoringOffer;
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
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(true));

        Long id = tutoringOfferRepository.findAll().get(0).getId();

        mockMvc.perform(get("/api/listings/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Java collections practice"));

        mockMvc.perform(get("/api/listings/search").param("tag", "COLLECTIONS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)));

        mockMvc.perform(get("/api/listings/search").param("tag", "python"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.totalElements").value(0))
                .andExpect(jsonPath("$.totalPages").value(0))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(true));

        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", ownerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].ownerId").value(ownerId));
    }

    @Test
    void paginationAndOutOfRangePage() throws Exception {
        TutorProfile owner = tutorProfileRepository.findById(ownerId).orElseThrow();
        tutoringOfferRepository.save(new TutoringOffer(
                "Java collections practice", "Beginner exercises on lists", Set.of("java"), owner));
        tutoringOfferRepository.save(new TutoringOffer(
                "Java streams practice", "Beginner exercises on streams", Set.of("java"), owner));
        tutoringOfferRepository.save(new TutoringOffer(
                "Python basics practice", "Beginner exercises on Python", Set.of("python"), owner));

        mockMvc.perform(get("/api/listings").param("page", "1").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.first").value(false))
                .andExpect(jsonPath("$.last").value(true));

        mockMvc.perform(get("/api/listings/search")
                        .param("tag", "java").param("page", "1").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(2));

        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", ownerId)
                        .param("page", "0").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements").value(3));

        mockMvc.perform(get("/api/listings").param("page", "9").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2));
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
                                  "description": "Patched description"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Java streams practice"))
                .andExpect(jsonPath("$.description").value("Patched description"))
                .andExpect(jsonPath("$.ownerId").value(ownerId));

        mockMvc.perform(patch("/api/listings/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Patched description"));

        mockMvc.perform(patch("/api/listings/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "topicTags": []
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.topicTags", hasSize(0)));
    }

    @Test
    void patchExplicitNullIsRejectedAndDataUnchanged() throws Exception {
        Long id = createListingAndReturnId();

        mockMvc.perform(patch("/api/listings/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": null,
                                  "ownerId": null
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.title").exists())
                .andExpect(jsonPath("$.errors.ownerId").exists());

        mockMvc.perform(get("/api/listings/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Java collections practice"))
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
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.path").value("/api/listings"));

        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", 999999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        mockMvc.perform(get("/api/listings/{id}", 999999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.path").value("/api/listings/999999"));
    }

    @Test
    void invalidCreateReplacePatchIdAndPagingReturnBadRequest() throws Exception {
        Long id = createListingAndReturnId();

        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "",
                                  "description": "hi",
                                  "topicTags": ["java"],
                                  "ownerId": 0
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").exists())
                .andExpect(jsonPath("$.errors.description").exists())
                .andExpect(jsonPath("$.errors.ownerId").exists());

        mockMvc.perform(put("/api/listings/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Java streams practice",
                                  "description": "Beginner exercises on streams",
                                  "topicTags": ["java"]
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.ownerId").exists());

        mockMvc.perform(patch("/api/listings/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "ownerId": -1
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.ownerId").exists());

        mockMvc.perform(get("/api/listings/{id}", 0))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", 0))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/listings").param("page", "-1"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/listings").param("size", "101"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/listings/search"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.tag").exists());

        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ not json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Malformed request body"));
    }

    private Long createListingAndReturnId() throws Exception {
        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Java collections practice",
                                  "description": "Beginner exercises on lists and maps",
                                  "topicTags": ["collections", "java"],
                                  "ownerId": %d
                                }
                                """.formatted(ownerId)))
                .andExpect(status().isCreated());

        return tutoringOfferRepository.findAll().get(0).getId();
    }
}
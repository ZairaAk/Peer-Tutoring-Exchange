package edu.sst.peertutoringexchange.repository;

import edu.sst.peertutoringexchange.entity.TutorProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TutorProfileRepository extends JpaRepository<TutorProfile, Long> {

    Optional<TutorProfile> findByEmailIgnoreCase(String email);

    @Query(
            value = """
                    select distinct profile
                    from TutorProfile profile
                    join profile.subjectTags tag
                    where lower(tag) = lower(:tag)
                    """,
            countQuery = """
                    select count(distinct profile)
                    from TutorProfile profile
                    join profile.subjectTags tag
                    where lower(tag) = lower(:tag)
                    """
    )
    Page<TutorProfile> findDistinctByTag(@Param("tag") String tag, Pageable pageable);
}
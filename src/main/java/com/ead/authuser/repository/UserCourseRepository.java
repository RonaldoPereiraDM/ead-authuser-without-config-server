package com.ead.authuser.repository;

import com.ead.authuser.models.UserCourseModel;
import com.ead.authuser.models.UserModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface UserCourseRepository extends JpaRepository<UserCourseModel, UUID> {

	/* ESSE É O EQUIVALENTE SQL DESSA CONSULTA
	SELECT EXISTS (
	SELECT 1 FROM tb_users_courses
	WHERE course_id = 'abcdef12-3456-7890-abcd-ef1234567890'
	AND user_user_id = '546f8857-1938-4c6c-934c-da689c522680'
	);
	*/
    boolean existsByUserAndCourseId(UserModel userModel, UUID courseId);

    @Query(value = """
	SELECT * FROM tb_users_courses
	WHERE user_user_id = :userId;
	""", nativeQuery = true)
	List<UserCourseModel> findAllUserCoursesIntoUser(@Param("userId") UUID userId);

	boolean existsByCourseId(UUID courseId);

	@Modifying
	@Query(value = """
	DELETE FROM tb_users_courses
	WHERE course_id = :courseId;
	""", nativeQuery = true)
	void deleteAllByCourseId(@Param("courseId")UUID courseId);
}

package com.econobotTwo.EconobotTwoFinal;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AIResponseRepository extends JpaRepository<AIResponse, Long> {
    List<AIResponse> findByUser_Id(User users);

}

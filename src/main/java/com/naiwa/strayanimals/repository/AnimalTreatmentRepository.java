package com.naiwa.strayanimals.repository;

import com.naiwa.strayanimals.model.AnimalTreatment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface AnimalTreatmentRepository extends JpaRepository<AnimalTreatment, Long> {

    // 按时间倒序查询某只动物的所有医疗/绝育记录
    List<AnimalTreatment> findByAnimalIdOrderByTreatedOnDesc(Long animalId);

    // 检查某只动物是否已经做过某种治疗（比如判断是否已完成绝育或疫苗）
    boolean existsByAnimalIdAndTreatmentId(Long animalId, Long treatmentId);

    // 检查同一天是否重复登记了相同的治疗项目（对应数据库 uq_animal_treatment_day 约束）
    boolean existsByAnimalIdAndTreatmentIdAndTreatedOn(Long animalId, Long treatmentId, LocalDate treatedOn);
}
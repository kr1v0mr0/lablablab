package org.example.lab.dao;

import org.example.lab.entities.PointResult;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Named;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.util.List;

@Named
@ApplicationScoped
public class PointResultDAO {

    @PersistenceContext(unitName = "pointCheckerPU")
    private EntityManager entityManager;

    @Transactional
    public void save(PointResult result) {
        System.out.println("=== СОХРАНЕНИЕ В БАЗУ ДАННЫХ ===");
        System.out.println("Сохранение результата: X=" + result.getX() +
                ", Y=" + result.getY() + ", R=" + result.getR() +
                ", Hit=" + result.getHit());

        try {
            entityManager.persist(result);
            System.out.println("Успешно сохранено в БД: ID=" + result.getId());

            // Для отладки - проверим количество записей в БД
            Long count = entityManager.createQuery("SELECT COUNT(p) FROM PointResult p", Long.class)
                    .getSingleResult();
            System.out.println("Теперь в БД: " + count + " записей");

        } catch (Exception e) {
            System.err.println("ОШИБКА СОХРАНЕНИЯ В БД: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Ошибка сохранения в БД", e);
        }
    }

    public List<PointResult> findAll() {
        System.out.println("=== ЗАПРОС ВСЕХ РЕЗУЛЬТАТОВ ИЗ БД ===");
        try {
            List<PointResult> results = entityManager.createQuery(
                            "SELECT p FROM PointResult p ORDER BY p.id DESC", PointResult.class)
                    .getResultList();
            System.out.println("Получено " + results.size() + " результатов из БД");
            return results;
        } catch (Exception e) {
            System.err.println("ОШИБКА ЧТЕНИЯ ИЗ БД: " + e.getMessage());
            e.printStackTrace();
            return List.of(); // возвращаем пустой список вместо null
        }
    }

    @Transactional
    public void clearResults() {
        System.out.println("=== ОЧИСТКА ВСЕХ ДАННЫХ ИЗ БД ===");
        try {
            int deletedCount = entityManager.createQuery("DELETE FROM PointResult")
                    .executeUpdate();
            System.out.println("Удалено " + deletedCount + " записей из БД");
        } catch (Exception e) {
            System.err.println("ОШИБКА ОЧИСТКИ БД: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Ошибка очистки БД", e);
        }
    }
}
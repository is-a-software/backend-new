package com.is.a.Software.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.is.a.Software.entity.Subscription;
import com.is.a.Software.entity.User;
import com.is.a.Software.entity.Enum.SubscriptionStatus;

import java.util.List;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, Integer> {

	Optional<Subscription> findTopByUserOrderByIdDesc(User user);

	Optional<Subscription> findTopByUserAndStatusOrderByIdDesc(User user, SubscriptionStatus status);

	List<Subscription> findByUserAndStatus(User user, SubscriptionStatus status);
}

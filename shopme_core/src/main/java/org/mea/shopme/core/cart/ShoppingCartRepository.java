package org.mea.shopme.core.cart;

import java.util.Optional;

import org.mea.shopme.core.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ShoppingCartRepository extends JpaRepository<ShoppingCart, Long> {
	
	Optional<ShoppingCart> findByUser(User user);
	
	@Query("""
			select c from ShoppingCart c
			left join fetch c.items
			where c.user = :user
			""")
	Optional<ShoppingCart> findByUserWithItems(@Param("user") User user);
}

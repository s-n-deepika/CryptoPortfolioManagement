/**
 * 
 */
package com.crypto.portfolio.entity;

import jakarta.persistence.*;

/**
 * Portfolio.java
 *
 * @author Deepika Seethareddyhalli Narayanareddy
 * @version 1.0
 */

@Entity
@Table(name = "portfolios")
public class Portfolio {
	
	public Portfolio() {
	}

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "crypto_id", nullable = false)
    private CryptoPrice crypto;

    @Column(nullable = false)
    private Double quantity;

    public Portfolio(Long id, User user, CryptoPrice crypto, Double quantity) {
        this.id = id;
        this.user = user;
        this.crypto = crypto;
        this.quantity = quantity;
    }
    
	/**
	 * @return the id
	 */
	public Long getId() {
		return id;
	}

	/**
	 * @param id the id to set
	 */
	public void setId(Long id) {
		this.id = id;
	}

	/**
	 * @return the user
	 */
	public User getUser() {
		return user;
	}

	/**
	 * @param user the user to set
	 */
	public void setUser(User user) {
		this.user = user;
	}

	/**
	 * @return the crypto
	 */
	public CryptoPrice getCrypto() {
		return crypto;
	}

	/**
	 * @param crypto the crypto to set
	 */
	public void setCrypto(CryptoPrice crypto) {
		this.crypto = crypto;
	}

	/**
	 * @return the quantity
	 */
	public Double getQuantity() {
		return quantity;
	}

	/**
	 * @param quantity the quantity to set
	 */
	public void setQuantity(Double quantity) {
		this.quantity = quantity;
	}
    
}


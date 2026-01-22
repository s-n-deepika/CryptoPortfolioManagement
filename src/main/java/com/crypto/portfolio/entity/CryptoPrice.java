package com.crypto.portfolio.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "cryptoprices")
public class CryptoPrice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long cryptoId;

    @Column(nullable = false, unique = true)
    private String cryptoName;

    @Column(nullable = false)
    private Double price;

	/**
	 * @return the cryptoId
	 */
	public Long getCryptoId() {
		return cryptoId;
	}

	/**
	 * @param cryptoId the cryptoId to set
	 */
	public void setCryptoId(Long cryptoId) {
		this.cryptoId = cryptoId;
	}

	/**
	 * @return the cryptoName
	 */
	public String getCryptoName() {
		return cryptoName;
	}

	/**
	 * @param cryptoName the cryptoName to set
	 */
	public void setCryptoName(String cryptoName) {
		this.cryptoName = cryptoName;
	}

	/**
	 * @return the price
	 */
	public Double getPrice() {
		return price;
	}

	/**
	 * @param price the price to set
	 */
	public void setPrice(Double price) {
		this.price = price;
	}
    
}

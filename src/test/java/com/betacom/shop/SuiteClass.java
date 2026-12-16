package com.betacom.shop;

import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

import com.betacom.shop.carts.CartsControllerTest;
import com.betacom.shop.carts.CartsServiceTest;
import com.betacom.shop.categories.CategoriesControllerTest;
import com.betacom.shop.categories.CategoriesServiceTest;
import com.betacom.shop.orders.OrderItemsControllerTest;
import com.betacom.shop.orders.OrderItemsServiceTest;
import com.betacom.shop.orders.OrdersControllerTest;
import com.betacom.shop.orders.OrdersServiceTest;
import com.betacom.shop.products.ProductsControllerTest;
import com.betacom.shop.products.ProductsServiceTest;
import com.betacom.shop.productsvariant.ProductsVariantControllerTest;
import com.betacom.shop.productsvariant.ProductsVariantServiceTest;
import com.betacom.shop.reviews.ReviewsControllerTest;
import com.betacom.shop.reviews.ReviewsServiceTest;
import com.betacom.shop.security.TokenFalsificatiTest;
import com.betacom.shop.upload.UploadControllerTest;
import com.betacom.shop.upload.UploadSizeTest;
import com.betacom.shop.users.UsersControllerTest;
import com.betacom.shop.users.UsersServiceTest;

@Suite
@SelectClasses({
	ECommerceProjectApplicationTests.class,
	ProductsVariantServiceTest.class,
	ProductsVariantControllerTest.class,
	UsersServiceTest.class,
	UsersControllerTest.class,
	TokenFalsificatiTest.class,
	ReviewsServiceTest.class,
	ReviewsControllerTest.class,
	CategoriesServiceTest.class,
	CategoriesControllerTest.class,
	ProductsServiceTest.class,
	ProductsControllerTest.class,
	UploadControllerTest.class,
	UploadSizeTest.class,
	CartsServiceTest.class,
	CartsControllerTest.class,
	OrdersServiceTest.class,
	OrdersControllerTest.class,
	OrderItemsServiceTest.class,
	OrderItemsControllerTest.class
})
public class SuiteClass {

}

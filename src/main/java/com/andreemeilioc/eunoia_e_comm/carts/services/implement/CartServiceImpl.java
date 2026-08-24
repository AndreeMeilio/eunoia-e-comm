package com.andreemeilioc.eunoia_e_comm.carts.services.implement;

import com.andreemeilioc.eunoia_e_comm.accounts.models.entities.Account;
import com.andreemeilioc.eunoia_e_comm.carts.mappers.CartMapper;
import com.andreemeilioc.eunoia_e_comm.carts.models.dtos.requests.CartItemQuantityWritingRequest;
import com.andreemeilioc.eunoia_e_comm.carts.models.dtos.requests.CartWritingRequest;
import com.andreemeilioc.eunoia_e_comm.carts.models.dtos.responses.CartItemBasicResponse;
import com.andreemeilioc.eunoia_e_comm.carts.models.dtos.responses.CartWithItemsResponse;
import com.andreemeilioc.eunoia_e_comm.carts.models.entities.Cart;
import com.andreemeilioc.eunoia_e_comm.carts.models.entities.CartItem;
import com.andreemeilioc.eunoia_e_comm.carts.repositories.CartItemRepository;
import com.andreemeilioc.eunoia_e_comm.carts.repositories.CartRepository;
import com.andreemeilioc.eunoia_e_comm.carts.services.contract.CartServiceContract;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.ResourceNotFoundException;
import com.andreemeilioc.eunoia_e_comm.core.utils.AuthUtils;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.Product;
import com.andreemeilioc.eunoia_e_comm.products.repositories.ProductRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CartServiceImpl implements CartServiceContract {

    @Autowired
    private CartRepository cartRepository;
    @Autowired
    private CartItemRepository cartItemRepository;
    @Autowired
    private ProductRepository productRepositry;
    @Autowired
    private AuthUtils authUtils;
    @Autowired
    private CartMapper cartMapper;

    @Override
    public CartWithItemsResponse addItemToCart(CartWritingRequest request) {
        final Account account = authUtils.getActiveAccount();
        final Product product = productRepositry.findById(request.getProductId()).orElseThrow(
                () -> new ResourceNotFoundException("Product with id " + request.getProductId() + " has not been found")
        );
        Cart cart = cartRepository.findByAccount(account).orElseGet(
                () -> cartRepository.save(new Cart(account))
        );
        CartItem cartItem = new CartItem(
                product, request.getQuantity(), cart
        );
        cartItem = cartItemRepository.save(cartItem);
        cart.getCartItems().add(cartItem);

        CartWithItemsResponse response = cartMapper.cartEntityToWithItemsResponse(cart);
        return calculatePrices(response);
    }

    @Transactional
    @Override
    public CartWithItemsResponse removeItemToCart(String productId) {
        final Account account = authUtils.getActiveAccount();
        final Cart cart = cartRepository.findByAccount(account).orElseThrow(
                () -> new ResourceNotFoundException("Cart for account " + account.getUsername() + " has not been found")
        );
        final Product product = productRepositry.findById(productId).orElseThrow(
                () -> new ResourceNotFoundException("Product with id " + productId + " has not been found")
        );
        final CartItem cartItem = cartItemRepository.findByCartAndProduct(cart, product).orElseThrow(
                () -> new ResourceNotFoundException("Cart Item with cart id and product id of " + cart.getId() + " " + productId + " has not been found")
        );
        cart.getCartItems().remove(cartItem);

        CartWithItemsResponse response = cartMapper.cartEntityToWithItemsResponse(cart);
        response.setTotalItems(0);
        response.setTotalPrices(BigDecimal.valueOf(0.00));

        return calculatePrices(response);
    }

    @Override
    public CartWithItemsResponse getCartAccount() {
        final Account account = authUtils.getActiveAccount();
        return cartMapper.cartEntityToWithItemsResponse(cartRepository.findByAccount(account).orElseThrow(
                () -> new ResourceNotFoundException("Cart for account " + account.getUsername() + " has not been found")
        ));
    }

    @Transactional
    @Override
    public CartWithItemsResponse clearCartAccount() {
        final Account account = authUtils.getActiveAccount();
        final Cart cart = cartRepository.findByAccount(account).orElseThrow(
                () -> new ResourceNotFoundException("Cart for account " + account.getUsername() + " has not been found")
        );
        cart.getCartItems().clear();

        return cartMapper.cartEntityToWithItemsResponse(cart);
    }

    @Transactional
    @Override
    public CartWithItemsResponse updateQuantityCartItem(CartItemQuantityWritingRequest request) {
        final Account account = authUtils.getActiveAccount();
        final Cart cart = cartRepository.findByAccount(account).orElseThrow(
                () -> new ResourceNotFoundException("Cart for account " + account.getUsername() + " has not been found")
        );

        CartItem cartItem = cartItemRepository.findById(request.getCartItemId()).orElseThrow(
                () -> new ResourceNotFoundException("Cart item with id " + request.getCartItemId() + " has not been found")
        );

        if (request.getQuantity().compareTo(BigDecimal.ZERO) == 0){
            cart.getCartItems().remove(cartItem);
        } else {
            cartItem.setQuantity(request.getQuantity());
        }

        return calculatePrices(cartMapper.cartEntityToWithItemsResponse(cart));
    }

    private CartWithItemsResponse calculatePrices(CartWithItemsResponse response){
        BigDecimal totalCartPrice = BigDecimal.valueOf(0.00);
        Set<CartItemBasicResponse> tempCartItem = new HashSet<>();

        for (CartItemBasicResponse cartItemBasicResponse: response.getItems()){
            BigDecimal totalItemPrice = cartItemBasicResponse.getProduct().getUnitPrice().multiply(cartItemBasicResponse.getQuantity()).setScale(2, RoundingMode.HALF_UP);
            cartItemBasicResponse.setTotalPrice(totalItemPrice);

            totalCartPrice = totalCartPrice.add(totalItemPrice);

            tempCartItem.add(cartItemBasicResponse);
        }

        response.setItems(tempCartItem);
        response.setTotalItems(response.getItems().size());
        response.setTotalPrices(totalCartPrice.setScale(2, RoundingMode.HALF_UP));

        return response;
    }
}

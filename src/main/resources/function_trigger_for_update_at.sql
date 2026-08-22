CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS '
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
' LANGUAGE plpgsql;

create trigger roles_update_at
    before update on roles
    for each row
    execute function update_updated_at_column();

create trigger account_profile_update_at
    before update on account_profile
    for each row
    execute function update_updated_at_column();

create trigger account_role_update_at
    before update on account_roles
    for each row
    execute function update_updated_at_column();

create trigger accounts_update_at
    before update on accounts
    for each row
    execute function update_updated_at_column();

create trigger addresses_update_at
    before update on addresses
    for each row
    execute function update_updated_at_column();

create trigger cart_items_update_at
    before update on cart_items
    for each row
    execute function update_updated_at_column();

create trigger carts_update_at
    before update on carts
    for each row
    execute function update_updated_at_column();

create trigger categories_update_at
    before update on categories
    for each row
    execute function update_updated_at_column();

create trigger discount_products_update_at
    before update on discount_products
    for each row
    execute function update_updated_at_column();

create trigger discounts_update_at
    before update on discounts
    for each row
    execute function update_updated_at_column();

create trigger order_discounts_at
    before update on order_discounts
    for each row
    execute function update_updated_at_column();

create trigger order_items_at
    before update on order_items
    for each row
    execute function update_updated_at_column();

create trigger order_payment_at
    before update on order_payments
    for each row
    execute function update_updated_at_column();

create trigger order_shipment_at
    before update on order_shipments
    for each row
    execute function update_updated_at_column();

create trigger orders_at
    before update on orders
    for each row
    execute function update_updated_at_column();

create trigger products_at
    before update on products
    for each row
    execute function update_updated_at_column();

create trigger review_product_documents_at
    before update on review_product_documents
    for each row
    execute function update_updated_at_column();

create trigger review_products_at
    before update on review_products
    for each row
    execute function update_updated_at_column();
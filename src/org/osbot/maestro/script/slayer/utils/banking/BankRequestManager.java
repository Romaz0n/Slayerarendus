package org.osbot.maestro.script.slayer.utils.banking;

import org.osbot.maestro.script.slayer.utils.slayeritem.SlayerInventoryItem;
import org.osbot.rs07.api.model.Item;
import org.osbot.rs07.script.MethodProvider;

import java.util.*;
import java.util.function.Predicate;

public class BankRequestManager {

    private final LinkedList<BankRequest> requests;

    public BankRequestManager() {
        this.requests = new LinkedList<>();
    }

    public boolean requestPending() {
        return !requests.isEmpty();
    }

    public boolean requiredRequestPending() {
        return requests.stream().anyMatch(new Predicate<BankRequest>() {
            @Override
            public boolean test(BankRequest bankRequest) {
                return bankRequest.isRequired();
            }
        });
    }

    public void addRequest(BankRequest request) {
        if (requests.contains(request)) {
            return;
        }
        this.requests.add(request);
    }

    public void flush() {
        requests.clear();
    }

    private void applyDeposites(MethodProvider provider) {
        try {
            // FIX: Loo ajutised listid et vältida concurrent modification
            LinkedList<BankRequest> currentRequests = new LinkedList<>(requests);
            LinkedList<BankRequest> depositsToAdd = new LinkedList<>();

            // FIX: Kogu kaitstud esemete nimekiri
            List<String> protectedItems = new ArrayList<>();

            // 1. Lisa kõik ootel olevad withdraw requestide esemed
            for (BankRequest request : currentRequests) {
                if (request instanceof WithdrawRequest && request.getItem() != null && request.getItem().getName() != null) {
                    protectedItems.add(request.getItem().getName());
                }
            }

            // 2. Lisa kõik levinud toidu esemed
            protectedItems.add("Tuna");
            protectedItems.add("Monkfish");
            protectedItems.add("Trout");
            protectedItems.add("Salmon");
            protectedItems.add("Lobster");
            protectedItems.add("Shark");
            protectedItems.add("Bass");
            protectedItems.add("Swordfish");

            // 3. Lisa slayer esemed
            protectedItems.add("Enchanted gem");
            protectedItems.add("Slayer ring");
            protectedItems.add("Ice cooler");
            protectedItems.add("Rock hammer");
            protectedItems.add("Mirror shield");

            outter:
            for (Item item : provider.getInventory().getItems()) {
                if (item == null || item.getName() == null) {
                    continue;
                }

                String itemName = item.getName();

                // FIX: Kontrolli kas ese on juba deposit listis
                for (BankRequest request : currentRequests) {
                    if (request instanceof DepositRequest &&
                            request.getItem() != null &&
                            request.getItem().getName() != null &&
                            request.getItem().getName().equals(itemName)) {
                        continue outter;
                    }
                }

                // FIX: Kontrolli kas ese on kaitstud
                for (String protectedItem : protectedItems) {
                    if (protectedItem != null && protectedItem.equalsIgnoreCase(itemName)) {
                        continue outter;
                    }
                }

                // FIX: Kontrolli kas meil on selle eseme jaoks withdraw request
                boolean hasWithdrawRequest = false;
                for (BankRequest request : currentRequests) {
                    if (request instanceof WithdrawRequest &&
                            request.getItem() != null &&
                            request.getItem().getName() != null &&
                            request.getItem().getName().equals(itemName)) {
                        hasWithdrawRequest = true;
                        break;
                    }
                }

                if (hasWithdrawRequest) {
                    continue outter;
                }

                // FIX: Turvaline stackable kontroll
                boolean stackable = false;
                try {
                    if (item.getDefinition() != null) {
                        stackable = item.getDefinition().isStackable();
                    }
                } catch (Exception e) {
                    stackable = false;
                }

                // FIX: Lisa deposit ainult kui ese pole kaitstud
                depositsToAdd.add(new DepositRequest(new SlayerInventoryItem(itemName, item.getAmount(), stackable)));
            }

            // FIX: Lisa kõik depositid korraga
            requests.addAll(depositsToAdd);
            sort();

        } catch (Exception e) {
            provider.log("Error in applyDeposites: " + e.getMessage());
        }
    }

    private void sort() {
        try {
            requests.sort(new Comparator<BankRequest>() {
                @Override
                public int compare(BankRequest o1, BankRequest o2) {
                    // FIX: Handle null requests
                    if (o1 == null || o2 == null) {
                        return 0;
                    }

                    if (o1 instanceof DepositRequest) {
                        return 1; // Deposits last
                    } else if (o2 instanceof DepositRequest) {
                        return -1; // Withdraws first
                    } else if (o1.isRequired() && !o2.isRequired()) {
                        return -1; // Required items first
                    } else if (!o1.isRequired() && o2.isRequired()) {
                        return 1; // Non-required items last
                    } else if (o1.getInventorySpaceRequired() < o2.getInventorySpaceRequired()) {
                        return -1; // Smaller items first
                    } else if (o2.getInventorySpaceRequired() < o1.getInventorySpaceRequired()) {
                        return 1; // Larger items last
                    }
                    return 0;
                }
            });
        } catch (Exception e) {
            // Ignore sorting errors
        }
    }

    public LinkedList<BankRequest> getOptimizedList(MethodProvider provider) {
        try {
            applyDeposites(provider);

            int invySpace = 0;
            Iterator<BankRequest> requestIterator = requests.iterator();

            // FIX: Create new list to avoid concurrent modification
            LinkedList<BankRequest> optimizedList = new LinkedList<>();

            while (requestIterator.hasNext()) {
                BankRequest request = requestIterator.next();
                if (request == null) {
                    requestIterator.remove();
                    continue;
                }

                if (request instanceof DepositRequest) {
                    // FIX: Always process deposit requests
                    optimizedList.add(request);
                } else if (invySpace + request.getInventorySpaceRequired() <= 28) {
                    invySpace += request.getInventorySpaceRequired();
                    optimizedList.add(request);
                } else if (invySpace < 28) {
                    // FIX: Adjust amount if we have some space left
                    request.overrideAmount(28 - invySpace);
                    optimizedList.add(request);
                    invySpace = 28; // Inventory full
                } else {
                    // FIX: Remove from original list but don't add to optimized
                    requestIterator.remove();
                }
            }
            return optimizedList;
        } catch (Exception e) {
            // FIX: Return empty list instead of crashing
            provider.log("Error optimizing bank requests: " + e.getMessage());
            return new LinkedList<>();
        }
    }
}
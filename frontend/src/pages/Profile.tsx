import { useState } from "react";
import { useNavigate, useSearchParams } from "react-router";
import { CreditCard, Receipt, type LucideIcon } from "lucide-react";
import BillingDetails from "@/components/billing-details/BillingDetails";
import Orders from "@/components/order/Orders";
import FunctionalButton from "@/components/generic/FunctionalButton";
import { Badge } from "@/components/ui/badge";
import { useStateWithDebouncedAndSavedVal } from "@/hooks/useManageDebouncedAndSavedVal";
import { RoutePath } from "@/main";
import { useAppSelector } from "@/store/redux";
import { deserializeEnumStable } from "@/lib/utils";

export const PROFILE_TAB_ENTRY_NAME = "profile-tab";

// eslint-disable-next-line react-refresh/only-export-components
export const ProfileTab = {
  ORDERS: "orders",
  BILLING: "billing",
} as const;

export type ProfileTab = (typeof ProfileTab)[keyof typeof ProfileTab];

const deserializeProfileTabStable = (
  str: string | null,
): ProfileTab | undefined => deserializeEnumStable(str, ProfileTab);

const getInitialProfileTab = (searchParams: URLSearchParams): ProfileTab =>
  deserializeProfileTabStable(searchParams.get(PROFILE_TAB_ENTRY_NAME)) ??
  deserializeProfileTabStable(localStorage.getItem(PROFILE_TAB_ENTRY_NAME)) ??
  ProfileTab.ORDERS;

const PROFILE_TABS: { id: ProfileTab; label: string; Icon: LucideIcon }[] = [
  {
    id: ProfileTab.ORDERS,
    label: "Orders",
    Icon: Receipt,
  },
  {
    id: ProfileTab.BILLING,
    label: "Billing Details",
    Icon: CreditCard,
  },
];

export default function Profile() {
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const userInfo = useAppSelector((state) => state.AccessToken.userInfo);

  // We try to get the initial tab from the search params or local storage, therefore there won't be any refreshes when
  // the user naviagates to the profile with exact search params or local storage entry.
  const [initialTab] = useState<ProfileTab>(() =>
    getInitialProfileTab(searchParams),
  );

  const { val: activeTab, setValInstantlyStable: setActiveTab } =
    useStateWithDebouncedAndSavedVal<ProfileTab>(initialTab, {
      entryName: PROFILE_TAB_ENTRY_NAME,
      defaultValIfNotSavedAtAll: ProfileTab.ORDERS,
      saveValInLocalStorage: true,
      saveValInSearchParams: true,
      deserializeStable: deserializeProfileTabStable,
      debouncingTime: 0,
    });

  if (!userInfo) {
    return (
      <div className="flex flex-col items-center gap-4 py-12 text-center">
        <p className="text-muted-foreground">Log in to view your profile.</p>
        <FunctionalButton onClick={() => navigate(`/${RoutePath.LOGIN}`)}>
          Log in
        </FunctionalButton>
      </div>
    );
  }

  return (
    <section className="w-full max-w-5xl mx-auto flex flex-col gap-6 self-start">
      <header className="flex flex-wrap items-center justify-between gap-4 border-b pb-4">
        <div className="space-y-1">
          <p className="text-xs uppercase tracking-wider text-muted-foreground font-semibold">
            Account
          </p>
          <div className="flex items-center gap-2">
            <h1 className="text-2xl font-extrabold tracking-tight">
              {userInfo.username}
            </h1>
            <Badge variant="outline" className="text-[10px] uppercase">
              {userInfo.role}
            </Badge>
          </div>
        </div>

        <div
          role="tablist"
          aria-label="Profile sections"
          className="inline-flex bg-muted p-1 rounded-lg border gap-1"
        >
          {PROFILE_TABS.map(({ id, label, Icon }) => {
            const isActive = activeTab === id;
            return (
              <FunctionalButton
                key={id}
                role="tab"
                aria-selected={isActive}
                variant={isActive ? "default" : "ghost"}
                size="sm"
                onClick={() => setActiveTab(id)}
                className="gap-2"
              >
                <Icon className="h-4 w-4" />
                {label}
              </FunctionalButton>
            );
          })}
        </div>
      </header>

      <div role="tabpanel">
        {activeTab === ProfileTab.ORDERS && <Orders />}
        {activeTab === ProfileTab.BILLING && <BillingDetails />}
      </div>
    </section>
  );
}

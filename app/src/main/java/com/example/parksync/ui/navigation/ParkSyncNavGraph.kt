package com.example.parksync.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.parksync.model.SampleData
import com.example.parksync.model.UserRole
import com.example.parksync.ui.auth.AuthState
import com.example.parksync.ui.auth.AuthViewModel
import com.example.parksync.ui.driver.DriverViewModel
import com.example.parksync.ui.iot.IotViewModel
import com.example.parksync.ui.orgadmin.OrgAdminViewModel
import com.example.parksync.ui.superadmin.SuperAdminViewModel
import com.example.parksync.ui.screens.AddLotScreen
import com.example.parksync.ui.screens.AddOrgScreen
import com.example.parksync.ui.screens.AdminOrgsScreen
import com.example.parksync.ui.screens.AdminScreen
import com.example.parksync.ui.screens.AllLotsScreen
import com.example.parksync.ui.screens.BookingScreen
import com.example.parksync.ui.screens.CheckOutScreen
import com.example.parksync.ui.screens.DeleteAccountScreen
import com.example.parksync.ui.screens.DetailsScreen
import com.example.parksync.ui.screens.HelpScreen
import com.example.parksync.ui.screens.IncomeScreen
import com.example.parksync.ui.screens.MainScreen
import com.example.parksync.ui.screens.MapPickerScreen
import com.example.parksync.ui.screens.MyBookingsScreen
import com.example.parksync.ui.screens.OrgBookingsScreen
import com.example.parksync.ui.screens.OrgDetailScreen
import com.example.parksync.ui.screens.OrgHomeScreen
import com.example.parksync.ui.screens.OrgLotsScreen
import com.example.parksync.ui.screens.OrgParkingScreen
import com.example.parksync.ui.screens.OrgStaffScreen
import com.example.parksync.ui.screens.PayFailedScreen
import com.example.parksync.ui.screens.PaymentScreen
import com.example.parksync.ui.screens.PaymentsScreen
import com.example.parksync.ui.screens.ProfileScreen
import com.example.parksync.ui.screens.ReceiptScreen
import com.example.parksync.ui.screens.RecoverScreen
import com.example.parksync.ui.screens.SignInScreen
import com.example.parksync.ui.screens.SignUpScreen
import com.example.parksync.ui.screens.StaffCheckScreen
import com.example.parksync.ui.screens.StaffFormScreen
import com.example.parksync.ui.screens.StaffTodayScreen
import com.example.parksync.ui.screens.UsersScreen
import com.example.parksync.ui.screens.VehiclesScreen
import com.example.parksync.ui.screens.WalkInScreen
import com.example.parksync.ui.staff.StaffViewModel

object NavRoutes {
    const val SIGN_IN = "sign_in"
    const val SIGN_UP = "sign_up"
    const val RECOVER = "recover"
    const val MAIN = "main"
    const val DETAILS = "details/{lotId}"
    const val BOOKING = "booking/{bookingId}"
    const val PAYMENT = "payment/{lotId}"
    const val RECEIPT = "receipt/{bookingId}"
    const val PAY_FAILED = "pay_failed"
    const val MY_BOOKINGS = "my_bookings"
    const val VEHICLES = "vehicles"
    const val PROFILE = "profile"
    const val HELP = "help"
    const val DELETE_ACCOUNT = "delete_account"

    // Super Admin Routes
    const val ADMIN_HOME = "admin_home"
    const val ADMIN_ORGS = "admin_orgs"
    const val ADD_ORG = "add_org"
    const val ORG_DETAIL = "org_detail/{orgId}"
    const val USERS = "users"
    const val ALL_LOTS = "all_lots"
    const val PAYMENTS = "payments"

    // Org Admin Routes
    const val ORG_HOME = "org_home"
    const val ORG_LOTS = "org_lots"
    const val ADD_LOT = "add_lot"
    const val ORG_PARKING = "org_parking/{lotId}"
    const val MAP_PICKER = "map_picker"
    const val ORG_STAFF = "org_staff"
    const val STAFF_FORM = "staff_form?staffId={staffId}"
    const val ORG_BOOKINGS = "org_bookings"
    const val INCOME = "income"

    // Staff Routes
    const val STAFF_CHECK = "staff_check"
    const val WALK_IN = "walk_in?plate={plate}"
    const val STAFF_TODAY = "staff_today"
    const val CHECK_OUT = "check_out/{bookingId}"

    fun details(lotId: String) = "details/$lotId"
    fun booking(bookingId: String) = "booking/$bookingId"
    fun payment(lotId: String) = "payment/$lotId"
    fun receipt(bookingId: String) = "receipt/$bookingId"
    fun orgDetail(orgId: String) = "org_detail/$orgId"
    fun orgParking(lotId: String) = "org_parking/$lotId"
    fun staffForm(staffId: String? = null) = if (staffId != null) "staff_form?staffId=$staffId" else "staff_form"
    fun walkIn(plate: String? = null) = if (!plate.isNullOrBlank()) "walk_in?plate=$plate" else "walk_in"
    fun checkOut(bookingId: String) = "check_out/$bookingId"
}

@Composable
fun ParkSyncNavGraph() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = remember { AuthViewModel() }
    val driverViewModel: DriverViewModel = remember { DriverViewModel() }
    val staffViewModel: StaffViewModel = remember { StaffViewModel() }
    val orgAdminViewModel: OrgAdminViewModel = remember { OrgAdminViewModel() }
    val superAdminViewModel: SuperAdminViewModel = remember { SuperAdminViewModel() }
    val iotViewModel: IotViewModel = remember { IotViewModel() }

    val authState by authViewModel.uiState.collectAsState()
    val superAdminUiState by superAdminViewModel.uiState.collectAsState()
    val currentUser = (authState as? AuthState.Authenticated)?.user

    var selectedRole by remember { mutableStateOf(currentUser?.role ?: UserRole.DRIVER) }

    LaunchedEffect(currentUser) {
        currentUser?.id?.let { driverId ->
            driverViewModel.setDriverId(driverId)
        }
        currentUser?.lotId?.let { lotId ->
            if (lotId.isNotBlank()) {
                staffViewModel.setAssignedLotId(lotId)
            }
        }
        currentUser?.orgId?.let { orgId ->
            if (orgId.isNotBlank()) {
                orgAdminViewModel.setOrgId(orgId)
            }
        }
    }

    // Synchronize navigation on AuthState changes
    LaunchedEffect(authState) {
        when (val state = authState) {
            is AuthState.Authenticated -> {
                selectedRole = state.user.role
                driverViewModel.setDriverId(state.user.id)
                val currentRoute = navController.currentDestination?.route
                val targetRoute = when (state.user.role) {
                    UserRole.DRIVER -> NavRoutes.MAIN
                    UserRole.STAFF -> NavRoutes.STAFF_CHECK
                    UserRole.ORG_ADMIN -> NavRoutes.ORG_HOME
                    UserRole.SUPER_ADMIN -> NavRoutes.ADMIN_HOME
                }
                if (currentRoute == NavRoutes.SIGN_IN || currentRoute == NavRoutes.SIGN_UP || currentRoute == null) {
                    navController.navigate(targetRoute) {
                        popUpTo(NavRoutes.SIGN_IN) { inclusive = true }
                    }
                }
            }
            is AuthState.Unauthenticated -> {
                val currentRoute = navController.currentDestination?.route
                if (currentRoute != NavRoutes.SIGN_IN && currentRoute != NavRoutes.SIGN_UP && currentRoute != NavRoutes.RECOVER) {
                    navController.navigate(NavRoutes.SIGN_IN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            }
            else -> {}
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = NavRoutes.SIGN_IN
            ) {
                // Auth & Driver Screens
                composable(NavRoutes.SIGN_IN) {
                    SignInScreen(
                        authViewModel = authViewModel,
                        onSignIn = { email, roleStr ->
                            val roleEnum = when (roleStr) {
                                "Staff" -> UserRole.STAFF
                                "Org Admin" -> UserRole.ORG_ADMIN
                                "Super Admin" -> UserRole.SUPER_ADMIN
                                else -> UserRole.DRIVER
                            }
                            authViewModel.signIn(email, "password123")
                            authViewModel.switchRoleForTesting(roleEnum)
                        },
                        onForgotPassword = { navController.navigate(NavRoutes.RECOVER) },
                        onCreateAccount = { navController.navigate(NavRoutes.SIGN_UP) }
                    )
                }

                composable(NavRoutes.SIGN_UP) {
                    SignUpScreen(
                        authViewModel = authViewModel,
                        onSignUp = { email ->
                            authViewModel.signUp(email, "password123")
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(NavRoutes.RECOVER) {
                    RecoverScreen(
                        authViewModel = authViewModel,
                        onSendReset = { email ->
                            authViewModel.sendPasswordReset(email)
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(NavRoutes.MAIN) {
                    MainScreen(
                        driverViewModel = driverViewModel,
                        onSelectLot = { lot ->
                            driverViewModel.selectLot(lot)
                            navController.navigate(NavRoutes.details(lot.id))
                        },
                        onOpenProfile = { navController.navigate(NavRoutes.PROFILE) }
                    )
                }

                composable(
                    route = NavRoutes.DETAILS,
                    arguments = listOf(navArgument("lotId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val lotId = backStackEntry.arguments?.getString("lotId")
                    val driverUiState = driverViewModel.uiState.collectAsState().value
                    val lot = driverUiState.lots.find { it.id == lotId }
                        ?: SampleData.sampleLots.find { it.id == lotId }
                        ?: SampleData.sampleLots.first()

                    DetailsScreen(
                        lot = lot,
                        driverViewModel = driverViewModel,
                        iotViewModel = iotViewModel,
                        onReserveSpot = { navController.navigate(NavRoutes.payment(lot.id)) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(
                    route = NavRoutes.BOOKING,
                    arguments = listOf(navArgument("bookingId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val bookingId = backStackEntry.arguments?.getString("bookingId")
                    val driverUiState = driverViewModel.uiState.collectAsState().value
                    val booking = driverUiState.allBookings.find { it.id == bookingId }
                        ?: SampleData.sampleBookings.find { it.id == bookingId }
                        ?: SampleData.sampleBookings.first()

                    BookingScreen(
                        booking = booking,
                        driverViewModel = driverViewModel,
                        onNavigate = { navController.navigate(NavRoutes.MAIN) },
                        onCancel = { navController.popBackStack() },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(
                    route = NavRoutes.PAYMENT,
                    arguments = listOf(navArgument("lotId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val lotId = backStackEntry.arguments?.getString("lotId")
                    val driverUiState = driverViewModel.uiState.collectAsState().value
                    val lot = driverUiState.lots.find { it.id == lotId }
                        ?: SampleData.sampleLots.find { it.id == lotId }
                        ?: SampleData.sampleLots.first()

                    PaymentScreen(
                        lot = lot,
                        driverViewModel = driverViewModel,
                        onPaymentSuccess = { booking ->
                            navController.navigate(NavRoutes.receipt(booking.id))
                        },
                        onPaymentFailed = { navController.navigate(NavRoutes.PAY_FAILED) },
                        onManageVehicles = { navController.navigate(NavRoutes.VEHICLES) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(
                    route = NavRoutes.RECEIPT,
                    arguments = listOf(navArgument("bookingId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val bookingId = backStackEntry.arguments?.getString("bookingId")
                    val driverUiState = driverViewModel.uiState.collectAsState().value
                    val booking = driverUiState.allBookings.find { it.id == bookingId }
                        ?: SampleData.sampleBookings.find { it.id == bookingId }
                        ?: SampleData.sampleBookings.first()

                    ReceiptScreen(
                        booking = booking,
                        driverViewModel = driverViewModel,
                        onBack = { navController.navigate(NavRoutes.MAIN) }
                    )
                }

                composable(NavRoutes.PAY_FAILED) {
                    PayFailedScreen(
                        onRetry = { navController.popBackStack() },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(NavRoutes.MY_BOOKINGS) {
                    MyBookingsScreen(
                        driverViewModel = driverViewModel,
                        onSelectBooking = { booking ->
                            navController.navigate(NavRoutes.booking(booking.id))
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(NavRoutes.VEHICLES) {
                    VehiclesScreen(
                        driverViewModel = driverViewModel,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(NavRoutes.PROFILE) {
                    ProfileScreen(
                        currentUser = currentUser,
                        onMyBookings = { navController.navigate(NavRoutes.MY_BOOKINGS) },
                        onMyVehicles = { navController.navigate(NavRoutes.VEHICLES) },
                        onHelp = { navController.navigate(NavRoutes.HELP) },
                        onSignOut = {
                            authViewModel.signOut()
                            navController.navigate(NavRoutes.SIGN_IN) {
                                popUpTo(0) { inclusive = true }
                            }
                        },
                        onDeleteAccount = {
                            authViewModel.signOut()
                            navController.navigate(NavRoutes.DELETE_ACCOUNT)
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(NavRoutes.HELP) {
                    HelpScreen(
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(NavRoutes.DELETE_ACCOUNT) {
                    DeleteAccountScreen(
                        onConfirmDelete = {
                            authViewModel.signOut()
                            navController.navigate(NavRoutes.SIGN_IN) {
                                popUpTo(0) { inclusive = true }
                            }
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                // Super Admin Screens
                composable(NavRoutes.ADMIN_HOME) {
                    AdminScreen(
                        uiState = superAdminUiState,
                        onNavigateToSection = { section ->
                            when (section) {
                                "orgs" -> navController.navigate(NavRoutes.ADMIN_ORGS)
                                "users" -> navController.navigate(NavRoutes.USERS)
                                "lots" -> navController.navigate(NavRoutes.ALL_LOTS)
                                "payments" -> navController.navigate(NavRoutes.PAYMENTS)
                            }
                        },
                        onOpenProfile = { navController.navigate(NavRoutes.PROFILE) }
                    )
                }

                composable(NavRoutes.ADMIN_ORGS) {
                    AdminOrgsScreen(
                        organizations = superAdminUiState.organizations,
                        onSelectOrg = { org ->
                            superAdminViewModel.selectOrg(org)
                            navController.navigate(NavRoutes.orgDetail(org.id))
                        },
                        onAddOrg = { navController.navigate(NavRoutes.ADD_ORG) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(NavRoutes.ADD_ORG) {
                    AddOrgScreen(
                        onOrgCreated = { name, email ->
                            superAdminViewModel.addOrganization(name, email) { success ->
                                if (success) {
                                    navController.popBackStack()
                                }
                            }
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(
                    route = NavRoutes.ORG_DETAIL,
                    arguments = listOf(navArgument("orgId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val orgId = backStackEntry.arguments?.getString("orgId") ?: ""
                    val org = superAdminUiState.organizations.find { it.id == orgId }
                        ?: superAdminUiState.selectedOrg
                        ?: SampleData.sampleOrgs.first()
                    OrgDetailScreen(
                        org = org,
                        onSaveOrg = { updated ->
                            superAdminViewModel.updateOrganization(updated)
                        },
                        onSuspendOrg = {
                            superAdminViewModel.suspendOrganization(org.id) {
                                navController.popBackStack()
                            }
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(NavRoutes.USERS) {
                    UsersScreen(
                        users = superAdminUiState.users,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(NavRoutes.ALL_LOTS) {
                    AllLotsScreen(
                        lots = superAdminUiState.lots,
                        onSelectLot = { lot ->
                            orgAdminViewModel.selectLot(lot)
                            navController.navigate(NavRoutes.orgParking(lot.id))
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(NavRoutes.PAYMENTS) {
                    PaymentsScreen(
                        payments = superAdminUiState.payments,
                        onBack = { navController.popBackStack() }
                    )
                }

                // Org Admin Screens
                composable(NavRoutes.ORG_HOME) {
                    val orgUiState by orgAdminViewModel.uiState.collectAsState()
                    OrgHomeScreen(
                        uiState = orgUiState,
                        onLotsClick = { navController.navigate(NavRoutes.ORG_LOTS) },
                        onStaffClick = { navController.navigate(NavRoutes.ORG_STAFF) },
                        onBookingsClick = { navController.navigate(NavRoutes.ORG_BOOKINGS) },
                        onIncomeClick = { navController.navigate(NavRoutes.INCOME) },
                        onOpenProfile = { navController.navigate(NavRoutes.PROFILE) }
                    )
                }

                composable(NavRoutes.ORG_LOTS) {
                    val orgUiState by orgAdminViewModel.uiState.collectAsState()
                    OrgLotsScreen(
                        lots = orgUiState.lots,
                        onSelectLot = { lot ->
                            orgAdminViewModel.selectLot(lot)
                            navController.navigate(NavRoutes.orgParking(lot.id))
                        },
                        onAddLot = {
                            orgAdminViewModel.selectLot(null)
                            navController.navigate(NavRoutes.ADD_LOT)
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(NavRoutes.ADD_LOT) {
                    val orgUiState by orgAdminViewModel.uiState.collectAsState()
                    AddLotScreen(
                        onLotCreated = { name, address, totalSpots, pricePerHour ->
                            orgAdminViewModel.addLot(
                                name = name,
                                address = address,
                                totalSpots = totalSpots,
                                pricePerHour = pricePerHour,
                                onSuccess = { navController.popBackStack() }
                            )
                        },
                        onPickLocation = { navController.navigate(NavRoutes.MAP_PICKER) },
                        selectedLat = orgUiState.pickedLat,
                        selectedLng = orgUiState.pickedLng,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(
                    route = NavRoutes.ORG_PARKING,
                    arguments = listOf(navArgument("lotId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val lotId = backStackEntry.arguments?.getString("lotId")
                    val orgUiState by orgAdminViewModel.uiState.collectAsState()
                    val lot = orgUiState.lots.find { it.id == lotId }
                        ?: SampleData.sampleLots.find { it.id == lotId }
                        ?: SampleData.sampleLots.first()

                    OrgParkingScreen(
                        lot = lot,
                        selectedLat = orgUiState.pickedLat,
                        selectedLng = orgUiState.pickedLng,
                        onPickLocation = { navController.navigate(NavRoutes.MAP_PICKER) },
                        onSave = { updatedLot ->
                            orgAdminViewModel.updateLot(updatedLot) {
                                navController.popBackStack()
                            }
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(NavRoutes.MAP_PICKER) {
                    val orgUiState by orgAdminViewModel.uiState.collectAsState()
                    val initialLat = orgUiState.pickedLat ?: orgUiState.selectedLot?.latitude ?: 37.7749
                    val initialLng = orgUiState.pickedLng ?: orgUiState.selectedLot?.longitude ?: -122.4194

                    MapPickerScreen(
                        initialLat = initialLat,
                        initialLng = initialLng,
                        onLocationSelected = { lat, lng ->
                            orgAdminViewModel.setLocationCoordinates(lat, lng)
                            navController.popBackStack()
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(NavRoutes.ORG_STAFF) {
                    val orgUiState by orgAdminViewModel.uiState.collectAsState()
                    OrgStaffScreen(
                        staffMembers = orgUiState.staffList,
                        onSelectStaff = { staff ->
                            orgAdminViewModel.selectStaff(staff)
                            navController.navigate(NavRoutes.staffForm(staff.id))
                        },
                        onAddStaff = {
                            orgAdminViewModel.selectStaff(null)
                            navController.navigate(NavRoutes.staffForm())
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(
                    route = NavRoutes.STAFF_FORM,
                    arguments = listOf(navArgument("staffId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    })
                ) { backStackEntry ->
                    val staffId = backStackEntry.arguments?.getString("staffId")
                    val orgUiState by orgAdminViewModel.uiState.collectAsState()
                    val staffMember = orgUiState.staffList.find { it.id == staffId }
                        ?: SampleData.sampleStaff.find { it.id == staffId }
                    val lots = orgUiState.lots.ifEmpty { SampleData.sampleLots }

                    StaffFormScreen(
                        staffMember = staffMember,
                        availableLots = lots,
                        onSave = { name, email, lotId ->
                            if (staffMember != null) {
                                val updated = staffMember.copy(
                                    name = name,
                                    email = email,
                                    lotId = lotId.ifBlank { null }
                                )
                                orgAdminViewModel.updateStaff(updated) {
                                    navController.popBackStack()
                                }
                            } else {
                                orgAdminViewModel.addStaff(name, email, lotId) {
                                    navController.popBackStack()
                                }
                            }
                        },
                        onRemove = if (staffMember != null) {
                            {
                                orgAdminViewModel.removeStaff(staffMember.id) {
                                    navController.popBackStack()
                                }
                            }
                        } else null,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(NavRoutes.ORG_BOOKINGS) {
                    val orgUiState by orgAdminViewModel.uiState.collectAsState()
                    OrgBookingsScreen(
                        bookings = orgUiState.bookings,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(NavRoutes.INCOME) {
                    val orgUiState by orgAdminViewModel.uiState.collectAsState()
                    IncomeScreen(
                        incomeSummary = orgUiState.incomeSummary,
                        onBack = { navController.popBackStack() }
                    )
                }

                // Staff Screens
                composable(NavRoutes.STAFF_CHECK) {
                    StaffCheckScreen(
                        staffViewModel = staffViewModel,
                        onCheckInCode = { code ->
                            staffViewModel.verifyCode(code) { booking ->
                                navController.navigate(NavRoutes.checkOut(booking.id))
                            }
                        },
                        onWalkInCar = { navController.navigate(NavRoutes.walkIn()) },
                        onTodaysBookings = { navController.navigate(NavRoutes.STAFF_TODAY) },
                        onOpenProfile = { navController.navigate(NavRoutes.PROFILE) }
                    )
                }

                composable(
                    route = NavRoutes.WALK_IN,
                    arguments = listOf(navArgument("plate") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    })
                ) { backStackEntry ->
                    val initialPlate = backStackEntry.arguments?.getString("plate") ?: ""
                    WalkInScreen(
                        staffViewModel = staffViewModel,
                        iotViewModel = iotViewModel,
                        initialPlate = initialPlate,
                        onCheckInWalkIn = { plate, hours ->
                            staffViewModel.registerWalkIn(plate, hours) {
                                navController.navigate(NavRoutes.STAFF_TODAY)
                            }
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(NavRoutes.STAFF_TODAY) {
                    StaffTodayScreen(
                        staffViewModel = staffViewModel,
                        onSelectParkedCar = { booking ->
                            staffViewModel.selectCarForCheckout(booking)
                            navController.navigate(NavRoutes.checkOut(booking.id))
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(
                    route = NavRoutes.CHECK_OUT,
                    arguments = listOf(navArgument("bookingId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val bookingId = backStackEntry.arguments?.getString("bookingId")
                    val staffUiState by staffViewModel.uiState.collectAsState()
                    val booking = staffUiState.todaysParkedCars.find { it.id == bookingId }
                        ?: SampleData.sampleBookings.find { it.id == bookingId }
                        ?: SampleData.sampleBookings.first()

                    CheckOutScreen(
                        booking = booking,
                        staffViewModel = staffViewModel,
                        onConfirmCheckout = {
                            val amount = staffUiState.checkoutSummary?.totalFee ?: booking.amount
                            staffViewModel.confirmCheckout(amount) {
                                navController.navigate(NavRoutes.STAFF_CHECK) {
                                    popUpTo(NavRoutes.STAFF_CHECK) { inclusive = true }
                                }
                            }
                        },
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}

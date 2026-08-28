package com.example.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.LegalRuleEvaluator
import com.example.data.db.AppDatabase
import com.example.data.model.AuditLog
import com.example.data.model.CommoditySample
import com.example.data.model.ExtractedData
import com.example.data.model.NotificationItem
import com.example.data.model.SampleCommodityLibrary
import com.example.data.model.ScanRecord
import com.example.data.model.ScanStatus
import com.example.data.model.User
import com.example.data.model.UserRole
import com.example.data.model.Violation
import com.example.data.model.ViolationSeverity
import com.example.data.repository.PackCheckRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PackCheckViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PackCheckRepository(AppDatabase.getDatabase(application))

    val currentUser: StateFlow<User> = repository.currentUser
    val isAuthenticated: StateFlow<Boolean> = repository.isAuthenticated
    val authToken: StateFlow<String?> = repository.authToken

    val allScans: StateFlow<List<ScanRecord>> = repository.allScans
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val auditLogs: StateFlow<List<AuditLog>> = repository.allAuditLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<NotificationItem>> = repository.allNotifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unreadCount: StateFlow<Int> = repository.unreadNotificationCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // Active Inspection State
    private val _selectedSample = MutableStateFlow<CommoditySample?>(SampleCommodityLibrary.samples.first())
    val selectedSample: StateFlow<CommoditySample?> = _selectedSample.asStateFlow()

    private val _capturedBitmap = MutableStateFlow<Bitmap?>(null)
    val capturedBitmap: StateFlow<Bitmap?> = _capturedBitmap.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _scanProgressStep = MutableStateFlow("")
    val scanProgressStep: StateFlow<String> = _scanProgressStep.asStateFlow()

    private val _currentExtracted = MutableStateFlow(SampleCommodityLibrary.samples.first().sampleExtracted)
    val currentExtracted: StateFlow<ExtractedData> = _currentExtracted.asStateFlow()

    private val _currentViolations = MutableStateFlow<List<Violation>>(SampleCommodityLibrary.samples.first().sampleViolations)
    val currentViolations: StateFlow<List<Violation>> = _currentViolations.asStateFlow()

    private val _currentStatus = MutableStateFlow(SampleCommodityLibrary.samples.first().expectedCompliance)
    val currentStatus: StateFlow<ScanStatus> = _currentStatus.asStateFlow()

    // Inspection Inputs
    private val _productNameInput = MutableStateFlow(SampleCommodityLibrary.samples.first().name)
    val productNameInput: StateFlow<String> = _productNameInput.asStateFlow()

    private val _brandInput = MutableStateFlow(SampleCommodityLibrary.samples.first().brand)
    val brandInput: StateFlow<String> = _brandInput.asStateFlow()

    private val _categoryInput = MutableStateFlow(SampleCommodityLibrary.samples.first().category)
    val categoryInput: StateFlow<String> = _categoryInput.asStateFlow()

    private val _storeNameInput = MutableStateFlow("Reliance Smart Point, Rohini Sec 14")
    val storeNameInput: StateFlow<String> = _storeNameInput.asStateFlow()

    private val _storeLocationInput = MutableStateFlow("North Delhi Enforcement Zone")
    val storeLocationInput: StateFlow<String> = _storeLocationInput.asStateFlow()

    private val _batchNumberInput = MutableStateFlow("B-2405-EV")
    val batchNumberInput: StateFlow<String> = _batchNumberInput.asStateFlow()

    private val _inspectorNotesInput = MutableStateFlow("")
    val inspectorNotesInput: StateFlow<String> = _inspectorNotesInput.asStateFlow()

    private val _lastSavedScanId = MutableStateFlow<Long?>(null)
    val lastSavedScanId: StateFlow<Long?> = _lastSavedScanId.asStateFlow()

    private val _activeNoticeDoc = MutableStateFlow<Pair<ScanRecord, String>?>(null)
    val activeNoticeDoc: StateFlow<Pair<ScanRecord, String>?> = _activeNoticeDoc.asStateFlow()

    // Citizen Grievance State
    private val _citizenComplaintStatus = MutableStateFlow<String?>(null)
    val citizenComplaintStatus: StateFlow<String?> = _citizenComplaintStatus.asStateFlow()

    fun switchRole(role: UserRole) {
        repository.switchRole(role)
    }

    fun loginWithDemoAccount(demo: com.example.data.model.DemoAccount) {
        repository.loginWithDemoAccount(demo)
    }

    fun loginWithCredentials(email: String, password: String): Boolean {
        return repository.loginWithCredentials(email, password)
    }

    fun registerUser(name: String, region: String, email: String, password: String): Boolean {
        return repository.registerUser(name, region, email, password)
    }

    fun loginWithGoogle() {
        repository.loginWithGoogle()
    }

    fun logout() {
        repository.logout()
    }

    fun setCapturedBitmap(bitmap: Bitmap?) {
        _capturedBitmap.value = bitmap
        if (bitmap != null) {
            _productNameInput.value = "Captured Package Sample"
            _brandInput.value = "Packaged Good"
        }
    }

    fun clearCapturedBitmap() {
        _capturedBitmap.value = null
    }

    fun selectSample(sample: CommoditySample) {
        _capturedBitmap.value = null
        _selectedSample.value = sample
        _productNameInput.value = sample.name
        _brandInput.value = sample.brand
        _categoryInput.value = sample.category
        _currentExtracted.value = sample.sampleExtracted
        _currentViolations.value = sample.sampleViolations
        _currentStatus.value = sample.expectedCompliance
        _batchNumberInput.value = "B-${(1000..9999).random()}-${sample.brand.take(3).uppercase()}"
    }

    fun updateInputs(
        productName: String = _productNameInput.value,
        brand: String = _brandInput.value,
        category: String = _categoryInput.value,
        storeName: String = _storeNameInput.value,
        storeLocation: String = _storeLocationInput.value,
        batchNumber: String = _batchNumberInput.value,
        notes: String = _inspectorNotesInput.value
    ) {
        _productNameInput.value = productName
        _brandInput.value = brand
        _categoryInput.value = category
        _storeNameInput.value = storeName
        _storeLocationInput.value = storeLocation
        _batchNumberInput.value = batchNumber
        _inspectorNotesInput.value = notes
    }

    fun updateExtractedData(updated: ExtractedData) {
        _currentExtracted.value = updated
        val (status, violations) = LegalRuleEvaluator.evaluateCompliance(updated, productNameHint = _productNameInput.value)
        _currentStatus.value = status
        _currentViolations.value = violations
    }

    fun updateExtractedDataAndReevaluate(updated: ExtractedData) {
        _currentExtracted.value = updated
        val (status, violations) = LegalRuleEvaluator.evaluateCompliance(updated, productNameHint = _productNameInput.value)
        _currentStatus.value = status
        _currentViolations.value = violations
    }

    fun runScanProcess(customBitmap: Bitmap? = null) {
        val targetBitmap = customBitmap ?: _capturedBitmap.value
        viewModelScope.launch {
            _isScanning.value = true
            _scanProgressStep.value = "1/4: Initializing Multimodal Gemini Vision..."
            delay(400)
            _scanProgressStep.value = "2/4: Extracting Mandatory Rule 6 Declarations..."
            delay(500)
            _scanProgressStep.value = "3/4: Schedule II Font & Geometry Calculation..."
            delay(400)
            _scanProgressStep.value = "4/4: Assessing Legal Metrology Act 2009 Penalties..."
            
            val (extracted, violations) = repository.geminiService.analyzePackageImage(
                bitmap = targetBitmap,
                productHint = _productNameInput.value
            )

            // If we had a sample selected and no custom bitmap or target, use sample dataset
            val finalExtracted = if (targetBitmap == null && _selectedSample.value != null) {
                _selectedSample.value!!.sampleExtracted
            } else {
                extracted
            }

            val (status, finalViolations) = LegalRuleEvaluator.evaluateCompliance(finalExtracted)
            
            _currentExtracted.value = finalExtracted
            _currentViolations.value = finalViolations
            _currentStatus.value = status
            _isScanning.value = false
            _scanProgressStep.value = ""
        }
    }

    fun saveInspection(isPublic: Boolean = false, onSaved: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val id = repository.saveScan(
                productName = _productNameInput.value,
                brand = _brandInput.value,
                category = _categoryInput.value,
                storeName = _storeNameInput.value,
                storeLocation = _storeLocationInput.value,
                batchNumber = _batchNumberInput.value,
                packageAreaSqCm = 120.0,
                extracted = _currentExtracted.value,
                violations = _currentViolations.value,
                notes = _inspectorNotesInput.value,
                isPublic = isPublic
            )
            _lastSavedScanId.value = id
            onSaved(id)
        }
    }

    fun generateLegalNotice(scan: ScanRecord, onGenerated: (String) -> Unit = {}) {
        viewModelScope.launch {
            val noticeNo = repository.generateNoticeForScan(scan.id)
            _activeNoticeDoc.value = Pair(scan.copy(noticeGenerated = true, noticeNumber = noticeNo), noticeNo)
            onGenerated(noticeNo)
        }
    }

    fun viewNoticeForScan(scan: ScanRecord) {
        val noticeNo = scan.noticeNumber ?: "LM/DL/2024/SEZ-${1000 + scan.id}"
        _activeNoticeDoc.value = Pair(scan, noticeNo)
    }

    fun closeNoticeDoc() {
        _activeNoticeDoc.value = null
    }

    fun deleteScan(id: Long) {
        viewModelScope.launch {
            repository.deleteScan(id)
        }
    }

    fun markNotificationsRead() {
        viewModelScope.launch {
            repository.markNotificationsRead()
        }
    }

    fun parseExtracted(json: String) = repository.parseExtracted(json)
    fun parseViolations(json: String) = repository.parseViolations(json)

    fun submitCitizenComplaint(
        storeName: String,
        location: String,
        productName: String,
        complaintType: String,
        complaintNotes: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val dummyExtracted = ExtractedData(
                mrp = "Reported Overcharge",
                customerCareAddress = storeName,
                rawExtractedText = "Consumer Complaint: $complaintType. Notes: $complaintNotes"
            )
            val violations = listOf(
                Violation(
                    id = "CITIZEN-VIO-01",
                    ruleCode = "LMPC-CONSUMER-GRIEVANCE",
                    severity = ViolationSeverity.CRITICAL,
                    title = complaintType,
                    description = complaintNotes,
                    recommendation = "Deploy Field Officer for spot inspection and invoice verification.",
                    legalSection = "Section 36(1) of LM Act 2009 / Consumer Protection Act 2019"
                )
            )
            repository.saveScan(
                productName = productName,
                brand = "Consumer Reported",
                category = "Public Grievance",
                storeName = storeName,
                storeLocation = location,
                batchNumber = "GRIEVANCE-${(1000..9999).random()}",
                packageAreaSqCm = 100.0,
                extracted = dummyExtracted,
                violations = violations,
                notes = "Citizen Grievance: $complaintType | Details: $complaintNotes",
                isPublic = true
            )
            _citizenComplaintStatus.value = "Complaint #LM-NCH-2024-${(10000..99999).random()} successfully lodged with District Legal Metrology Officer!"
            onSuccess()
        }
    }

    fun clearCitizenStatus() {
        _citizenComplaintStatus.value = null
    }
}

package com.santiago.smithbetoficial.data.models

// com.yourcompany.smithbet.data.models

import com.google.firebase.firestore.DocumentId

data class Banner(
    @DocumentId val id: String = "",
    val imagen: String = "",
    val linkevento: String? = null
)
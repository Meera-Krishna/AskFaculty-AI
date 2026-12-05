package com.example.askfaculty.data.repository

import com.example.askfaculty.data.model.User

object FacultyDirectoryRepository {

    val FACULTY_LIST = listOf(
        User(
            uid = "ANKITHA_HOD_CSE_001",
            fullName = "Ankitha Sharma",
            designation = "HOD",
            department = "Computer Science and Engineering",
            institution = "Lovely Professional University",
            role = "Faculty",
            verificationStatus = "approved"
        ),
        User(
            uid = "FAC_DR_RAHUL_102",
            fullName = "Dr. Rahul Mehta",
            designation = "Professor",
            department = "Computer Science",
            institution = "Lovely Professional University",
            role = "Faculty",
            verificationStatus = "approved"
        ),
        User(
            uid = "FAC_DR_PRIYA_103",
            fullName = "Dr. Priya Nair",
            designation = "Associate Professor",
            department = "Computer Science",
            institution = "Lovely Professional University",
            role = "Faculty",
            verificationStatus = "approved"
        ),
        User(
            uid = "FAC_DR_ARJUN_104",
            fullName = "Dr. Arjun Kapoor",
            designation = "Assistant Professor",
            department = "Computer Science",
            institution = "Lovely Professional University",
            role = "Faculty",
            verificationStatus = "approved"
        ),
        User(
            uid = "FAC_DR_NEHA_105",
            fullName = "Dr. Neha Verma",
            designation = "Associate Professor",
            department = "Information Technology",
            institution = "Lovely Professional University",
            role = "Faculty",
            verificationStatus = "approved"
        ),
        User(
            uid = "FAC_DR_KARAN_106",
            fullName = "Dr. Karan Malhotra",
            designation = "Assistant Professor",
            department = "Information Technology",
            institution = "Lovely Professional University",
            role = "Faculty",
            verificationStatus = "approved"
        ),
        User(
            uid = "FAC_DR_SNEHA_107",
            fullName = "Dr. Sneha Iyer",
            designation = "Professor",
            department = "Mathematics",
            institution = "Lovely Professional University",
            role = "Faculty",
            verificationStatus = "approved"
        ),
        User(
            uid = "FAC_DR_AMIT_108",
            fullName = "Dr. Amit Sharma",
            designation = "Associate Professor",
            department = "Mathematics",
            institution = "Lovely Professional University",
            role = "Faculty",
            verificationStatus = "approved"
        ),
        User(
            uid = "FAC_DR_RITU_109",
            fullName = "Dr. Ritu Singh",
            designation = "Assistant Professor",
            department = "Electronics",
            institution = "Lovely Professional University",
            role = "Faculty",
            verificationStatus = "approved"
        ),
        User(
            uid = "FAC_DR_VIVEK_110",
            fullName = "Dr. Vivek Menon",
            designation = "Professor",
            department = "Electronics",
            institution = "Lovely Professional University",
            role = "Faculty",
            verificationStatus = "approved"
        ),
        User(
            uid = "FAC_DR_POOJA_111",
            fullName = "Dr. Pooja Gupta",
            designation = "Associate Professor",
            department = "Biotechnology",
            institution = "Lovely Professional University",
            role = "Faculty",
            verificationStatus = "approved"
        ),
        User(
            uid = "FAC_DR_SANDEEP_112",
            fullName = "Dr. Sandeep Rao",
            designation = "Assistant Professor",
            department = "Biotechnology",
            institution = "Lovely Professional University",
            role = "Faculty",
            verificationStatus = "approved"
        ),
        User(
            uid = "FAC_DR_NISHA_113",
            fullName = "Dr. Nisha Kapoor",
            designation = "Associate Professor",
            department = "Computer Science",
            institution = "Lovely Professional University",
            role = "Faculty",
            verificationStatus = "approved"
        ),
        User(
            uid = "FAC_DR_VARUN_114",
            fullName = "Dr. Varun Khanna",
            designation = "Assistant Professor",
            department = "Computer Science",
            institution = "Lovely Professional University",
            role = "Faculty",
            verificationStatus = "approved"
        ),
        User(
            uid = "FAC_DR_MEENAL_115",
            fullName = "Dr. Meenal Joshi",
            designation = "Professor",
            department = "Information Technology",
            institution = "Lovely Professional University",
            role = "Faculty",
            verificationStatus = "approved"
        )
    )

    fun searchFaculty(query: String): List<User> {
        val q = query.trim().lowercase()
        if (q.isBlank()) return FACULTY_LIST
        return FACULTY_LIST.filter {
            it.fullName.lowercase().contains(q) ||
                    it.uid.lowercase().contains(q) ||
                    it.department.lowercase().contains(q) ||
                    it.designation.lowercase().contains(q)
        }
    }
}

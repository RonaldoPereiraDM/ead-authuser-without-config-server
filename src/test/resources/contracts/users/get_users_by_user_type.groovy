package contracts.users

import org.springframework.cloud.contract.spec.Contract

Contract.make {
    description "Should return common users"

    request {
        method GET()
        url "/users"
        urlPath("/users") {
            queryParameters {
                parameter 'userType': equalTo("USER")
                parameter 'page': equalTo("0")
                parameter 'size': equalTo("10")
            }
        }
        headers {
            header("Authorization", "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6IkpvaG4gRG9lIiwiaWF0IjoxNTE2MjM5MDIyfQ.SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c")
        }
    }

    response {
        status OK()
        body([
                content: [
                        [
                                userId: "0c9521d0-69de-467c-a588-031e3db33263",
                                userName: "maria.souza",
                                email: "maria.souza@outlook.com",
                                password: regex('\\{bcrypt\\}.*'),
                                fullName: "Maria Souza",
                                userStatus: "BLOCKED",
                                userType: "USER",
                                phoneNumber: "11912345678",
                                imageUrl: anyUrl(),
                                creationDate: anyIso8601WithOffset(),
                                lastUpdateDate: anyIso8601WithOffset(),
                                links: [
                                        [
                                                rel: "self",
                                                href: anyUrl()
                                        ]
                                ]
                        ],
                        [
                                userId: "8d9c89a5-6e67-4814-82aa-d1d5d57af502",
                                userName: "isabela.martins",
                                email: "isabela.martins@yahoo.com",
                                password: regex('\\{bcrypt\\}.*'),
                                fullName: "Isabela Martins",
                                userStatus: "ACTIVE",
                                userType: "USER",
                                phoneNumber: "11987654321",
                                imageUrl: anyUrl(),
                                creationDate: anyIso8601WithOffset(),
                                lastUpdateDate: anyIso8601WithOffset(),
                                links: [
                                        [
                                                rel: "self",
                                                href: anyUrl()
                                        ]
                                ]
                        ],
                        [
                                userId: "c3792198-01b1-43ec-8fd0-76c0a3633523",
                                userName: "julia.ferreira",
                                email: "julia.ferreira@yahoo.com",
                                password: regex('\\{bcrypt\\}.*'),
                                fullName: "Julia Ferreira",
                                userStatus: "ACTIVE",
                                userType: "USER",
                                phoneNumber: "11956789012",
                                imageUrl: anyUrl(),
                                creationDate: anyIso8601WithOffset(),
                                lastUpdateDate: anyIso8601WithOffset(),
                                links: [
                                        [
                                                rel: "self",
                                                href: anyUrl()
                                        ]
                                ]
                        ],
                        [
                                userId: "546f8857-1938-4c6c-934c-da689c522680",
                                userName: "vladimir.putin",
                                email: "vladimir.putin@gmail.com",
                                password: regex('\\{bcrypt\\}.*'),
                                fullName: "Vladimir Putin",
                                userStatus: "ACTIVE",
                                userType: "USER",
                                phoneNumber: "11987654321",
                                imageUrl: anyUrl(),
                                creationDate: anyIso8601WithOffset(),
                                lastUpdateDate: anyIso8601WithOffset(),
                                links: [
                                        [
                                                rel: "self",
                                                href: anyUrl()
                                        ]
                                ]
                        ],
                        [
                                userId: "a2d893b2-6662-4e10-b22c-6b6b823c68fb",
                                userName: "volodymyr.zelenskyy",
                                email: "volodymyr.zelenskyy@gmail.com",
                                password: regex('\\{bcrypt\\}.*'),
                                fullName: "Volodymyr Zelenskyy",
                                userStatus: "ACTIVE",
                                userType: "USER",
                                phoneNumber: "11987654321",
                                imageUrl: anyUrl(),
                                creationDate: anyIso8601WithOffset(),
                                lastUpdateDate: anyIso8601WithOffset(),
                                links: [
                                        [
                                                rel: "self",
                                                href: anyUrl()
                                        ]
                                ]
                        ]

                ],
                page: [
                        size: 10,
                        totalElements: 5,
                        totalPages: 1,
                        number: 0
                ]
        ])
        headers {
            contentType(applicationJson())
        }
    }
}
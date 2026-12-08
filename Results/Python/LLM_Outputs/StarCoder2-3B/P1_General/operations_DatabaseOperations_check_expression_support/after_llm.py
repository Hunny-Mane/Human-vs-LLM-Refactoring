t_id,
        )
        self.assertEqual(
            self.get_response(self.url),
            self.expected_response,
        )
from django.test import TestCase
from django.urls import reverse

from.models import Category
from.serializers import CategorySerializer


class CategoryTestCase(TestCase):
    def setUp(self):
        self.category = Category.objects.create(
            name="Test Category",
        )
        self.expected_response = CategorySerializer(
            self.category,
            context={"request": self.request},
        ).data
        self.url = reverse(
            "category-detail",
            kwargs={"pk": self.category.pk},
        )
        self.request = self.client.get(
            self.url,
            HTTP_ACCEPT="application/json",
        )

    def test_get_category(self):
        self.assertEqual(
            self.request.status_code,
            200,
        )
        self.assertEqual(
            self.request.data,
            self.expected_response,
        )

    def test_get_category_by_id(self):
        self.assertEqual(
            self.request.status_code,
            200,
        )
        self.assertEqual(
            self.request.data,
            self.expected_response,
        )

    def test_get_category_by_id_with_invalid_id(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": self.category.pk + 1},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk": str(self.category.pk + 1)},
        )
        self.assertEqual(
            self.request.status_code,
            404,
        )

    def test_get_category_by_id_with_invalid_id_as_string(self):
        self.url = reverse(
            "category-detail",
            kwargs={"pk
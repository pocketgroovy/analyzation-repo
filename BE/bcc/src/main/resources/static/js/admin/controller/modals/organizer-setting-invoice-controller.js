(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('OrganizerInvoiceEditController', ['$http', '$scope', '$modalInstance', '$window', 'errorHandler', 'bootstrapModal', '$modal', 'organizer', 'prefectureValue', 'organizerResource', 'publicationStatus', 'bankAccountResource', 'userMemoResource',
        function ($http, $scope, $modalInstance, $window, errorHandler, bootstrapModal, $modal, organizer, prefectureValue, organizerResource, publicationStatus, bankAccountResource, userMemoResource) {
            var ctrl = this;
            ctrl.organizer = organizer.organizer;
            ctrl.adminRole = organizer.adminRole;
            ctrl.cast = {userId: ctrl.organizer.id, agencyCode: ctrl.organizer.agencyCode};
            ctrl.accountTypes = {
                "NORMAL": "普通",
                "TEMP": "当座"
            };

            ctrl.bankAccount = {
                accountNameType: "PERSONAL",
                businessCode: null,
                bankCode: null,
                branchCode: null,
                accountType: "NORMAL",
                accountNumber: null,
                accountHolderNameKana: null,
                accountHolderName: null,
                remarks: null,
                taxCode: null,
                agencyCode: ctrl.organizer.agencyCode ? ctrl.organizer.agencyCode : null
            };

            ctrl.isBusinessCodeError = false;
            ctrl.isAccountNumberError = false;
            ctrl.isAccountHolderNameKanaError = false;
            ctrl.isAccountHolderNameError = false;
            ctrl.isTaxCodeError = false;
            ctrl.isFormError = false;
            ctrl.isBranchError = false;
            ctrl.isValidateForm = false;
            ctrl.accountHolderNameRegex = new RegExp('^[\u4E00-\u9FFF0-9a-zA-Z\\s]{1,50}$');
            ctrl.accountHolderNameKanaRegex = new RegExp('^[\u30A0-\u30FFa-zA-Z0-9\\s]{1,50}$');
            ctrl.halfwidthNumberRegex = new RegExp("^[0-9]+$");
            ctrl.banks = [];
            ctrl.pageNumber = 1;
            ctrl.pageSize = 2000;
            ctrl.branchSelectList = [];
            ctrl.bankSelectList = [];
            ctrl.isBankNotExist = false;
            ctrl.isBranchNotExist = false;
            ctrl.isOwnerNameNotExist = false;
            ctrl.isCallTaxInfoError = false;

            ctrl.searchValue = "";
            ctrl.listbanks = [];
            ctrl.showOptions = false;
            ctrl.selectedBank = null;

            ctrl.searchValueBranch = "";
            ctrl.branchList = [];
            ctrl.showOptionsBranch = false;
            ctrl.selectedBranch = null;

            ctrl.filterFunction = function () {
                ctrl.showOptions = true;
                const searchValue = ctrl.searchValue === ctrl.selectedBank?.name ? "" : ctrl.searchValue;
                ctrl.listbanks = (ctrl.banks || []).filter(({ fullWidthKana }) =>
                    fullWidthKana?.toLowerCase().indexOf(searchValue.toLowerCase()) !== -1)
            }

            ctrl.filterFunctionBranch = function () {
                ctrl.showOptionsBranch = true;
                const searchValueBranch = ctrl.searchValueBranch === ctrl.selectedBranch?.branchName ? "" : ctrl.searchValueBranch;
                ctrl.branchList = (ctrl.branchSelectList || []).filter(({ fullWidthKana }) =>
                    fullWidthKana?.toLowerCase().indexOf(searchValueBranch.toLowerCase()) !== -1)
            }

            ctrl.clickItemBank = function (value, isCheck) {
                ctrl.selectedBank = value;
                ctrl.searchValue = value.name;
                ctrl.bankAccount.bankCode = value.code;
                ctrl.searchValueBranch = "";
                ctrl.selectedBranch = null;
                ctrl.getBranchByBankCode(value.code, isCheck);
                setTimeout(function () {
                    ctrl.showOptions = false;
                }, 0);
            }

            ctrl.clickItemBranch = function (value) {
                ctrl.selectedBranch = value;
                ctrl.searchValueBranch = value.branchName;
                setTimeout(function () {
                    document.getElementById("branch-select")?.classList.remove("show");
                    ctrl.showOptionsBranch = false;
                }, 100);
            }

            ctrl.focusSearch = function () {
                ctrl.filterFunction();
                ctrl.showOptions = true;
            }

            ctrl.focusSearchBranch = function () {
                ctrl.filterFunctionBranch();
                ctrl.showOptionsBranch = true;
            }

            ctrl.blurSearch = function () {
                ctrl.searchValue = ctrl.selectedBank?.name;
                setTimeout(function () {
                    ctrl.showOptions = false;
                }, 0);
                ctrl.isBankNotExist = false;
            }

            ctrl.blurSearchBranch = function () {
                if (ctrl.selectedBranch?.branchName) {
                    ctrl.searchValueBranch = ctrl.selectedBranch.branchName;
                } else {
                    ctrl.searchValueBranch = null;
                }
                setTimeout(function () {
                    ctrl.showOptionsBranch = false;
                }, 0);
                ctrl.isBranchNotExist = false;
            }

            ctrl.init = async function () {
                $http.get('/admin/api/organizer/bank-account/' + ctrl.organizer.id)
                    .then(function (res) {
                        if (res.data === '') {
                            ctrl.bankAccount.accountNameType =
                                ctrl.bankAccount.accountNameType ? ctrl.bankAccount.accountNameType : 'PERSONAL';
                            ctrl.bankAccount.accountType =
                                ctrl.bankAccount.accountType ? ctrl.bankAccount.accountType : 'NORMAL';
                            $http({
                                method: 'GET',
                                url: '/admin/api/banks',
                                data: '',
                                params: {
                                    fullWidthKana: '',
                                    pageNumber: ctrl.pageNumber,
                                    pageSize: ctrl.pageSize
                                }
                            }).then(res => {
                                ctrl.banks = res.data.data;
                                ctrl.listbanks = ctrl.banks;
                            });
                            ctrl.getBranchByBankCode(null);
                            ctrl.isFormError = true;
                        } else {
                            ctrl.bankAccount = res.data;
                            ctrl.isValidateForm = true;
                            $http({
                                method: 'GET',
                                url: '/admin/api/banks',
                                data: '',
                                params: {
                                    fullWidthKana: '',
                                    pageNumber: ctrl.pageNumber,
                                    pageSize: ctrl.pageSize
                                }
                            }).then(res => {
                                ctrl.banks = res.data.data;
                                ctrl.listbanks = ctrl.banks;
                                ctrl.bankInfoCheck = ctrl.listbanks.filter(e => e.code === ctrl.bankAccount.bankCode && e.name === ctrl.bankAccount.bankName).at(0);
                                if (ctrl.bankInfoCheck) {
                                    ctrl.clickItemBank(ctrl.bankInfoCheck, true);
                                } else {
                                    ctrl.searchValue = ctrl.bankAccount.bankName;
                                    ctrl.searchValueBranch = ctrl.bankAccount.branchName;
                                    ctrl.bankAccount.bankCode = null;
                                    ctrl.bankAccount.bankName = null;
                                    ctrl.bankAccount.branchCode = null;
                                    ctrl.bankAccount.branchName = null;
                                    ctrl.isBankNotExist = true;
                                    ctrl.isBranchNotExist = true;
                                }
                            });
                        }
                    });
            };

            ctrl.save = function () {
                ctrl.isOwnerNameNotExist = false;
                ctrl.isCallTaxInfoError = false;
                if (ctrl.bankAccount.accountNameType === 'LEGAL') {
                    ctrl.bankAccount.businessCode = ctrl.bankAccount.businessCode ? ctrl.bankAccount.businessCode.trim() : null;
                } else {
                    ctrl.bankAccount.businessCode = null;
                }
                ctrl.bankAccount.accountNumber = ctrl.bankAccount.accountNumber.trim();
                ctrl.bankAccount.accountHolderNameKana = ctrl.bankAccount.accountHolderNameKana.trim();
                ctrl.bankAccount.accountHolderName = ctrl.bankAccount.accountHolderName.trim();
                ctrl.bankAccount.remarks = ctrl.bankAccount.remarks ? ctrl.bankAccount.remarks.trim() : null;
                ctrl.bankAccount.taxCode = ctrl.bankAccount.taxCode ? ctrl.bankAccount.taxCode.trim() : null;
                ctrl.bankAccount.branchName = ctrl.selectedBranch.branchName;
                ctrl.bankAccount.branchCode = ctrl.selectedBranch.branchCode;

                if (ctrl.bankAccount.taxCode) {
                    bankAccountResource.getTax({taxCode: ctrl.bankAccount.taxCode}, function (res) {
                        if (!res.ownerName) {
                            ctrl.isOwnerNameNotExist = true;
                            ctrl.isFormError = true;
                        }
                        if (!ctrl.isOwnerNameNotExist) {
                            ctrl.saveBankAccount(ctrl.organizer.id, ctrl.bankAccount);
                        }
                    }, function (err) {
                        if (err.data.errorCode) {
                            ctrl.isCallTaxInfoError = true;
                            ctrl.isFormError = true;
                        }
                    })
                } else {
                    ctrl.saveBankAccount(ctrl.organizer.id, ctrl.bankAccount);
                }
            };

            ctrl.saveBankAccount = function (organizerId, bankAccount) {
                organizerResource.saveBankAccount({clientId: organizerId}, bankAccount, function (res) {
                    bootstrapModal.alert('振込口座・課税事業者登録番号が登録されました').result.then(function () {
                        ctrl.dismiss();
                        userMemoResource.get({userId: organizerId},
                            function (data) {
                                $modal.open({
                                    templateUrl: 'organizer_detail_modal',
                                    controller: 'OrganizerDetailController as ctrl',
                                    size: 'lg',
                                    resolve: {
                                        organizer: function () {
                                            return {
                                                organizer: angular.copy(ctrl.organizer),
                                                adminRole: ctrl.adminRole
                                            }
                                        },
                                        userMemo: function () {
                                            return {
                                                info: angular.copy(data.userMemo)
                                            }
                                        }
                                    }
                                });
                            })
                    });
                })
            }

            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }

            ctrl.backToOrganizerDetail = function () {
                $modalInstance.dismiss();
                userMemoResource.get({userId: ctrl.organizer.id},
                    function (data) {
                        $modal.open({
                            templateUrl: 'organizer_detail_modal',
                            controller: 'OrganizerDetailController as ctrl',
                            size: 'lg',
                            resolve: {
                                organizer: function () {
                                    return {
                                        organizer: angular.copy(ctrl.organizer),
                                        adminRole: ctrl.adminRole
                                    }
                                },
                                userMemo: function () {
                                    return {
                                        info: angular.copy(data.userMemo)
                                    }
                                }
                            }
                        });
                    })
            }

            ctrl.getBranchByBankCode = function (bankCode, isCheck) {
                if (bankCode) {
                    $http({
                        method: 'GET',
                        url: '/admin/api/branches',
                        data: '',
                        params: {
                            bankCode: bankCode,
                            fullWidthKana: '',
                            pageNumber: ctrl.pageNumber,
                            pageSize: ctrl.pageSize
                        }
                    }).then(res => {
                        ctrl.branches = res.data.data;
                        ctrl.branchSelectList = [];
                        for (let i = 0; i < ctrl.branches.length; i++) {
                            ctrl.branchSelectList.push({
                                index: i,
                                branchCode: ctrl.branches[i].branchCode,
                                branchName: ctrl.branches[i].branchName,
                                fullWidthKana: ctrl.branches[i].fullWidthKana,
                                exist: true
                            });
                            ctrl.branchList = ctrl.branchSelectList;
                        }
                        if (isCheck) {
                            ctrl.branchInfoCheck = ctrl.branches.filter(e => e.branchCode === ctrl.bankAccount.branchCode && e.branchName === ctrl.bankAccount.branchName).at(0);
                            if (ctrl.branchInfoCheck) {
                                ctrl.clickItemBranch(ctrl.branchInfoCheck);
                            } else {
                                ctrl.searchValueBranch = ctrl.bankAccount.branchName;
                                ctrl.bankAccount.branchCode = null;
                                ctrl.bankAccount.branchName = null;
                                if (ctrl.searchValueBranch) {
                                    ctrl.isBranchNotExist = true;
                                }
                            }
                        }
                    })
                } else {
                    ctrl.branchList = [];
                    ctrl.branchSelectList = [];
                }
            };

            $scope.$watchGroup([
                'ctrl.bankAccount.accountNameType',
                'ctrl.bankAccount.businessCode',
                'ctrl.bankAccount.accountHolderNameKana',
                'ctrl.bankAccount.accountNumber',
                'ctrl.bankAccount.accountHolderName',
                'ctrl.bankAccount.taxCode',
                'ctrl.isBranchNotExist',
                'ctrl.searchValueBranch'
            ], function (newval, data) {
                if (ctrl.isValidateForm === true) {
                    ctrl.validateBankAccountForm();
                } else {
                    ctrl.isValidateForm = true;
                }
            });

            ctrl.validateBusinessCode = function (field) {
                ctrl.isBusinessCodeError = !(field && field.length === 13 && ctrl.halfwidthNumberRegex.test(field));
            }

            ctrl.validateAccountNumber = function (field) {
                ctrl.isAccountNumberError = !(field && field.length <= 7 && ctrl.halfwidthNumberRegex.test(field));
            }

            ctrl.validateAccountHolderNameKana = function (field) {
                ctrl.isAccountHolderNameKanaError = !(field && field.length <= 50);
            }

            ctrl.validateAccountHolderName = function (field) {
                ctrl.isAccountHolderNameError = !(field && field.length <= 50);
            }

            ctrl.validateTaxCode = function (field) {
                if (field) {
                    ctrl.isTaxCodeError = !(field.length === 13 && ctrl.halfwidthNumberRegex.test(field));
                } else {
                    ctrl.isTaxCodeError = false;
                }
            }

            ctrl.validateBranch = function () {
                ctrl.isBranchError = ctrl.isBranchNotExist || !ctrl.searchValueBranch;
            }

            ctrl.resetIsOwnerNameNotExist = function () {
                ctrl.isOwnerNameNotExist = false;
                ctrl.isFormError = false;
                ctrl.isCallTaxInfoError = false;
            }

            ctrl.validateBankAccountForm = function () {
                ctrl.isFormError = false;
                if (ctrl.bankAccount.accountNameType === 'LEGAL') {
                    if (ctrl.bankAccount.businessCode) {
                        ctrl.validateBusinessCode(ctrl.bankAccount.businessCode);
                    } else {
                        ctrl.isFormError = true;
                    }
                }
                if (ctrl.bankAccount.accountNumber) {
                    ctrl.validateAccountNumber(ctrl.bankAccount.accountNumber);
                } else {
                    ctrl.isFormError = true;
                }
                if (ctrl.bankAccount.accountHolderName) {
                    ctrl.validateAccountHolderName(ctrl.bankAccount.accountHolderName);
                } else {
                    ctrl.isFormError = true;
                }
                if (ctrl.bankAccount.accountHolderNameKana) {
                    ctrl.validateAccountHolderNameKana(ctrl.bankAccount.accountHolderNameKana);
                } else {
                    ctrl.isFormError = true;
                }

                ctrl.validateTaxCode(ctrl.bankAccount.taxCode);
                ctrl.validateBranch();

                if (ctrl.isFormError) return;

                ctrl.isFormError = (ctrl.bankAccount.accountNameType === 'LEGAL' && ctrl.isBusinessCodeError) ||
                    ctrl.isAccountNumberError ||
                    ctrl.isAccountHolderNameKanaError ||
                    ctrl.isAccountHolderNameError ||
                    ctrl.isTaxCodeError ||
                    ctrl.isBranchError ||
                    ctrl.isBankNotExist;
            }
        }
    ]);
})();
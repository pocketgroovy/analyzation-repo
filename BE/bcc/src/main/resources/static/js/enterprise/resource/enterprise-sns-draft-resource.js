(function () {
  "use strict";

  var app = angular.module("BijinApp");
  app.factory("enterpriseSnsDraftResource", ["$resource", function ($resource) {
      return $resource("/enterprise/api/client/list/:id", { id: "@id" }, {
            getListPostDraft: {
                method: "GET",
                url: "/sns-post-draft/api/at-first-list?jobId=:jobId&modelId=:modelId&isGetAll=true",
                params: {
                jobId: "@jobId",
                modelId: "@modelId",
                },
            },
            getDetailDraft: {
                method: "GET",
                url: "/sns-post-draft/api/detail?snsPostDraftId=:snsPostDraftId&jobId=:jobId&modelId=:modelId&isGetAll=true",
                snsPostDraftId: "@snsPostDraftId",
                jobId: "@jobId",
                modelId: "@modelId",
            },
            createNewEmptyDraft: {
                method: "POST",
                url: "/sns-post-draft/api/create-at-first?jobId=:jobId&modelId=:modelId&isGetAll=true",
                params: {
                jobId: "@jobId",
                modelId: "@modelId",
                },
            },
            createNewEmptyReport: {
                method: "POST",
                url: "/sns-post-report/api/create-at-first?jobId=:jobId&modelId=:modelId&isGetAll=true",
                params: {
                jobId: "@jobId",
                modelId: "@modelId",
                },
            },
            registerReport: {
                method: "POST",
                url: "/sns-post-report/api/register-report",
                transformRequest: function(data) {
                    let formData = new FormData();
                    formData.append("snsPostReportId", data.snsPostReportId);
                    if (data.postUrl) {
                        formData.append("postUrl", data.postUrl)
                    } else {
                        formData.append("imageReport", data.imageReport[0])
                    }
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
            getListDraft: {
                method: "GET",
                url: "/sns-post-draft/api/response-draft-list?jobId=:jobId&modelId=:modelId",
                params: {
                jobId: "@jobId",
                modelId: "@modelId",
                },
            },
            getListReport: {
                method: "GET",
                url: "/sns-post-report/api/at-first-list?jobId=:jobId&modelId=:modelId",
                jobId: "@jobId",
                modelId: "@modelId",
            },
            getDetailReportCountAll: {
                method: "GET",
                url: "/sns-post-report/api/detail?snsPostReportId=:snsPostReportId&jobId=:jobId&modelId=:modelId&isGetAll=true",
                snsPostReportId: "@snsPostReportId",
                jobId: "@jobId",
                modelId: "@modelId",
            },
            getDetailReport: {
              method: "GET",
              url: "/sns-post-report/api/detail?snsPostReportId=:snsPostReportId&jobId=:jobId&modelId=:modelId&isGetAll=false",
              snsPostReportId: "@snsPostReportId",
              jobId: "@jobId",
              modelId: "@modelId",
            },
            copyPostDraft: {
                method: "POST",
                url: "/sns-post-draft/api/copy-draft?snsPostDraftId=:snsPostDraftId&jobId=:jobId&modelId=:modelId",
                params: {
                snsPostDraftId: "@snsPostDraftId",
                jobId: "@jobId",
                modelId: "@modelId",
                },
            },
            registerPostDraft: {
                method: "POST",
                url: "/sns-post-draft/api/register-draft?snsPostDraftId=:snsPostDraftId",
                params: {
                snsPostDraftId: "@snsPostDraftId",
                },
            },
            saveDraftImage: {
                method: "POST",
                url: "/sns-post-draft/api/update-draft/images",
                transformRequest: function(data) {
                    let formData = new FormData();
                    const imageArray = data.imageArray
                    formData.append("id", data.snsPostDraftId);
                    imageArray.map((item) => {
                        formData.append('images', item.file)
                    })
                    formData.append('isUpdate', new Blob([JSON.stringify(data.isUpdate)], { type: 'application/json' }));
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
            saveDraftMovie: {
                method: "POST",
                url: "/sns-post-draft/api/update-draft/video",
                transformRequest: function(data) {
                    let formData = new FormData();
                    formData.append("id", data.snsPostDraftId);
                    if (data.movieUrl) {
                        formData.append("videoUrl", data.movieUrl)
                    } else {
                        formData.append("video", data.movie)
                    }
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
            saveNoteDraft: {
                method: "POST",
                url: "/sns-post-draft/api/update-draft/note",
            },
            saveTextDraft: {
                method: "POST",
                url: "/sns-post-draft/api/update-draft/caption",
            },
            deletePostDraft: {
                method: "DELETE",
                url: "/sns-post-draft/api/delete-draft?snsPostDraftId=:snsPostDraftId&jobId=:jobId&modelId=:modelId&isGetAll=true",
                params: {
                snsPostDraftId: "@snsPostDraftId",
                jobId: "@jobId",
                modelId: "@modelId",
                },
            },
            saveReportInsight: {
                method: "POST",
                url: "/sns-post-insight/api/register-insight",
                transformRequest: function(data) {
                    let formData = new FormData();
                    const imageArray = data.imageArray
                    formData.append("reportId", data.snsPostReportId);
                    formData.append("jobId", data.jobId);
                    formData.append("modelId", data.modelId);
                    imageArray.map((item) => {
                        formData.append('imageInsightList', item.file)
                    })
                    if(data.isUpdate.length < 5){
                        for(let i = 0 ; i < 5 - data.isUpdate.length ; i++){
                            data.isUpdate.push("jpg");
                        }
                    }
                    formData.append('isUpdate', data.isUpdate);
                    return formData;
                },
                headers: { 'Content-Type': undefined }
            },
            clientResponseResubmit: {
                method: "PUT",
                url: "/sns-post-draft/api/client-response/resubmit",
            },
            clientResponseNoResubmit: {
                method: "PUT",
                url: "/sns-post-draft/api/client-response/no-resubmit",
            },
            clientResponseNoEdit: {
                method: "PUT",
                url: "/sns-post-draft/api/client-response/not-fix",
            },
            updateDraftView: {
                method: 'GET',
                url: '/sns-post-draft/api/update-view?snsPostDraftId=:snsPostDraftId&isView=:isView',
            }
        });
    }]);
})();
